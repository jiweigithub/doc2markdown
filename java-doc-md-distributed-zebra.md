# Java .doc 转 .md 转换工具 — 实现计划

## 上下文

项目 `doc2makrdown` 目前为空目录。用户需要一个 Java 命令行工具，将旧版 Word 二进制格式（.doc）转换为 Markdown（.md）。采用 Maven 构建，仅支持 .doc 格式，以命令行方式运行。

## 技术选型

| 层面 | 选择 | 理由 |
|------|------|------|
| 构建工具 | Maven | Java 标准 |
| .doc 解析 | Apache POI HWPF (5.3.0) | 解析旧版 .doc 二进制格式的业界标准 |
| CLI 框架 | picocli (4.7.6) | 注解驱动，自动生成 help/version |
| 日志 | SLF4J + Logback | 标准日志方案 |
| Java 版本 | 21 | LTS 版本 |
| 打包 | maven-shade-plugin | 生成 fat JAR，方便命令行使用 |

## 项目结构

```
doc2markdown/
├── pom.xml
└── src/
    ├── main/java/com/doc2markdown/
    │   ├── Doc2MdApp.java              # CLI入口，picocli参数解析
    │   ├── config/
    │   │   └── ConversionConfig.java   # 不可变配置对象
    │   ├── converter/
    │   │   ├── DocConverter.java       # 协调器：读取.doc → 产生MdElement列表 → 渲染为.md
    │   │   └── MarkdownRenderer.java   # 将MdElement列表渲染为Markdown字符串
    │   ├── classifier/
    │   │   ├── ParagraphClassifier.java # 将段落分类为MdElement类型
    │   │   └── HeadingDetector.java    # 通过样式/大纲/字号检测标题级别
    │   ├── extractor/
    │   │   ├── ListExtractor.java      # 列表检测和分组
    │   │   ├── TableExtractor.java     # 表格提取
    │   │   ├── ImageExtractor.java     # 图片提取和保存
    │   │   └── FormattingExtractor.java # 从CharacterRun提取TextRun（粗体/斜体）
    │   ├── model/
    │   │   ├── MdElement.java          # 标记接口
    │   │   ├── MdElementType.java      # 枚举：PARAGRAPH, HEADING, LIST_ITEM, TABLE, IMAGE, HR
    │   │   ├── MdParagraph.java        # 段落 + List<TextRun>
    │   │   ├── MdHeading.java          # 标题级别 + List<TextRun>
    │   │   ├── MdList.java             # 有序/无序 + List<MdListItem>
    │   │   ├── MdListItem.java         # 缩进级别 + List<TextRun>
    │   │   ├── MdTable.java            # 表头 + 表体
    │   │   ├── MdImage.java            # 文件路径 + alt文本
    │   │   ├── MdHorizontalRule.java   # 水平分割线
    │   │   └── TextRun.java            # text + bold + italic
    │   └── util/
    │       └── FilenameUtils.java      # 文件名处理
    └── test/java/com/doc2markdown/
        ├── converter/
        │   └── MarkdownRendererTest.java
        ├── classifier/
        │   └── HeadingDetectorTest.java
        └── util/
            └── FilenameUtilsTest.java
```

## CLI 设计

```bash
java -jar doc2markdown.jar <input.doc> [选项]

选项：
  -o, --output <path>       输出 .md 路径（默认：<输入文件名>.md）
  -d, --output-dir <dir>    输出目录（默认：输入文件所在目录）
  --image-dir <name>        图片子目录名（默认：<文件名>_images）
  --encoding <charset>      字符编码覆盖（默认：自动检测）
  --heading-h1 <size>       一级标题最小字号（半磅值，默认44=22pt）
  --heading-step <step>     各级标题字号递减量（半磅值，默认4=2pt）
  --no-images               跳过图片提取
  --flatten                 图片放在.md同目录而非子目录
  -v, --verbose             详细日志
  -h, --help                显示帮助
  -V, --version             显示版本
```

## 核心算法

### 1. 标题检测（HeadingDetector）

按优先级使用三种策略：
1. **样式名匹配**：检查段落的样式名称是否以 "heading" 开头，解析级别后缀
2. **大纲级别**：检查段落的 outlineLevel 属性
3. **字号启发式**：取段落中最大字符字号，按阈值映射到 H1-H6

默认阈值配置：
| 级别 | 最小半磅值 | 约等于 |
|------|-----------|--------|
| H1   | >= 44     | 22pt   |
| H2   | >= 40     | 20pt   |
| H3   | >= 36     | 18pt   |
| H4   | >= 32     | 16pt   |
| H5   | >= 28     | 14pt   |
| H6   | >= 24     | 12pt   |

### 2. 列表检测（ListExtractor）

- 通过 `paragraph.isInList()` 判断是否为列表项
- 通过 `ListData.getNumberStyle()` 判断有序/无序
- `DocConverter` 维护状态进行连续列表项的自动分组

### 3. 表格提取（TableExtractor）

- 预处理阶段用 `TableIterator` 扫描所有表格及占用的段落索引范围
- 主体循环中遇到表格起始段落时提取表格、跳过范围内的段落
- 首行若全部加粗则标记为表头

### 4. 图片提取（ImageExtractor）

- 遍历每个段落的 CharacterRun，检查 `PicturesTable.pictureInRun()`
- 提取并保存到图片目录，生成 `image_0001.png` 等文件名
- WMF/EMF 格式记录警告但仍保存

### 5. 格式化文本（FormattingExtractor）

- 遍历 CharacterRun，提取文本、粗体、斜体属性
- 相邻符元若格式化属性相同则合并

### 6. 表格跳过策略

```
预处理：找出所有表格的段落索引范围 [{start, end}, ...]
主体循环：
  若当前段落索引在某个表格范围中 → 跳过
  若当前段落索引等于表格起始索引 → 提取表格为MdTable
  否则 → 正常分类
```

## Markdown 渲染示例

| MdElement 类型 | 渲染输出 |
|----------------|---------|
| MdHeading(1) | `# 标题` |
| MdHeading(2) | `## 标题` |
| MdParagraph | `普通段落文本` |
| TextRun(bold) | `**粗体**` |
| TextRun(italic) | `*斜体*` |
| MdList(ordered) | `1. 项1\n2. 项2` |
| MdList(unordered) | `- 项1\n- 项2` |
| MdTable | GFM表格格式 |
| MdImage | `![alt](path)` |
| MdHorizontalRule | `---` |

## 异常与边界情况处理

- **文件不存在或路径错误** → 格式化错误信息，退出码 1
- **非 .doc 文件（如 .docx 或随机文件）** → 检测魔数 OLE2 签名，非 .doc 提示错误
- **空文档** → 输出空白 .md 文件
- **编码问题** → 默认自动检测，可通过 `--encoding` 覆盖
- **图片提取失败** → 跳过该图片，记录警告，继续转换
- **表格不规则（列数不一致）** → 短行用空字符串补齐
- **超大文件** → 流式处理，不将整个文档加载到内存（POI HWPF 本身已分页）
- **特殊字符** → 转义 Markdown 特殊字符（`*`, `_`, `[`, `` ` 等）

## 文件清单

### 需创建的文件（10个源文件 + 1个pom + 测试文件）

**配置**
- `pom.xml` — Maven构建配置

**源文件**
- `src/main/java/com/doc2markdown/Doc2MdApp.java` — CLI入口
- `src/main/java/com/doc2markdown/config/ConversionConfig.java` — 配置
- `src/main/java/com/doc2markdown/converter/DocConverter.java` — 协调器
- `src/main/java/com/doc2markdown/converter/MarkdownRenderer.java` — 渲染器
- `src/main/java/com/doc2markdown/model/*.java` — 9个模型类
- `src/main/java/com/doc2markdown/classifier/ParagraphClassifier.java` — 分类器
- `src/main/java/com/doc2markdown/classifier/HeadingDetector.java` — 标题检测
- `src/main/java/com/doc2markdown/extractor/*.java` — 4个提取器
- `src/main/java/com/doc2markdown/util/FilenameUtils.java` — 工具类

**测试文件**
- `src/test/java/com/doc2markdown/converter/MarkdownRendererTest.java`
- `src/test/java/com/doc2markdown/classifier/HeadingDetectorTest.java`
- `src/test/java/com/doc2markdown/util/FilenameUtilsTest.java`

## 验证方案

1. `mvn clean package -DskipTests` — 确保构建成功，生成 fat JAR
2. `mvn test` — 运行单元测试
3. 使用实际 .doc 文件测试：
   ```bash
   java -jar target/doc2markdown-1.0.0.jar sample.doc
   java -jar target/doc2markdown-1.0.0.jar sample.doc -o output.md -v
   java -jar target/doc2markdown-1.0.0.jar --no-images sample.doc
   ```
4. 验证生成的 .md 文件在 Markdown 编辑器中正确渲染
5. 测试边界情况：空文档、仅图片文档、表格密集文档
