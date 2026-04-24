# VLanguage Compiler Project

This project is a small educational compiler for a custom mini-language, implemented in Java. It demonstrates the main compiler phases and includes a simple Swing-based GUI for editing source code, compiling, and viewing results.

## Project Description

The compiler currently supports:

- Lexical analysis (tokenization)
- Parsing to build an abstract syntax tree (AST)
- Semantic checking for variable declarations and duplicate declarations
- Intermediate representation generation
- Simple target pseudo-assembly generation
- A user interface showing:
  - source editor
  - compilation output
  - AST view
  - IR view
  - target code view

The intended workflow is both interactive and file-based:

- `src/VLanguageCompiler.java` is the project entry point
- The default mode launches the GUI
- Command-line mode is supported with `--cli`

## Architecture

Source files are organized into modular compiler components:

- `src/compiler/`:
  - `Lexer.java` — tokenizes input source
  - `Parser.java` — constructs AST nodes
  - `SemanticAnalyzer.java` — checks variable semantics
  - `CompilerEngine.java` — orchestrates compilation stages and output generation
  - `CompilerUI.java` — provides a Swing-based desktop interface
- `src/compiler/ast/AST.java` — defines AST node classes

## How to Run

1. Open the project in VS Code.
2. Build the Java sources and ensure `javac` is available.
3. Run the project from the root of the workspace.

### GUI mode

Run without arguments to start the Swing IDE:

```bash
java -cp out VLanguageCompiler
```

### CLI mode

Compile a source file on the command line:

```bash
java -cp out VLanguageCompiler --cli path/to/source.vl
```

Or type source code directly until `END` is entered.
