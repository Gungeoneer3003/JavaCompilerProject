### Previous README Stuff
(I decided to keep this here to show what I had before I started on the section below)

For M2:  
After specifying a .mini file in the configurations, you can then run MiniCompiler.java to create CFGOutput.ll.  
Then, using this new file, you can then run the following command to compile the program using clang:  
&emsp;clang CFGOutput.ll src\main\resources\mini_runtime.c -o target\mixed.exe  
At which point, you can then run the executable from the root directory using:  
&emsp;./target/mixed.exe


For M3:  
AI Usage: The AI Codex was used to make a test script for which to run the benchmarks quickly and efficiently. The test script has been named testScript.ps1 and testOne.ps1.
I also used AI to make a plan for myself in this milestone.  
You can use these test scripts using the following commands:  
&emsp;./testOne.ps1 < "<abolute path of .mini file>"  
&emsp;./testScript.ps1

For M5 & M6:  
The files produced by running CreateARM.ps1 should be placed on the server and then compiled using  
&emsp;gcc armServerDemo.s miniRuntime.c -o armServerDemo


## Building and Running the Compiler

### Requirements

This project uses Java 21 preview features and Maven-managed dependencies.

Install or have available:

- Java/JDK 21
- Maven, or the required jars already downloaded in your local `.m2` cache
- PowerShell for the root test scripts
- `clang` for LLVM/CFG tests
- For ARM benchmark execution on WSL: `aarch64-linux-gnu-gcc`, `qemu-aarch64`, and ARM64 runtime libraries

Rather than move all the benchmarks to the Cal Poly ARM server, I decided to try to run the ARM tests locally. To do that (on WSL/Ubuntu), the ARM tools can be installed with:

```bash
sudo apt update
sudo apt install gcc-aarch64-linux-gnu qemu-user libc6-arm64-cross
```

If you do this and Maven dependencies are missing, then run:

```bash
mvn dependency:resolve
```



### Building the Compiler

I used Intellij and Maven (a Maven project) to be able to build the compiler and then run it. Additionally, the powershell scripts compile the Java source automatically before running tests. However, if you want to compile manually from the project root, then you can run this code:

```powershell
New-Item -ItemType Directory -Force -Path target\classes
javac --enable-preview --release 21 -cp "target\classes;$env:USERPROFILE\.m2\repository\org\antlr\antlr4-runtime\4.13.2\antlr4-runtime-4.13.2.jar;$env:USERPROFILE\.m2\repository\org\glassfish\javax.json\1.1.4\javax.json-1.1.4.jar" -d target\classes (Get-ChildItem src\main\java -Recurse -Filter *.java).FullName
```

(On WSL/Linux, use `:` instead of `;` in the classpath)

### Running the Compiler Directly

After compiling the Java sources, run `MiniCompiler` from the project root:

```powershell
java --enable-preview -cp "target\classes;$env:USERPROFILE\.m2\repository\org\antlr\antlr4-runtime\4.13.2\antlr4-runtime-4.13.2.jar;$env:USERPROFILE\.m2\repository\org\glassfish\javax.json\1.1.4\javax.json-1.1.4.jar" MiniCompiler -register "C:\absolute\path\to\program.mini"
```

Backend options:

- `-register` - uses the ARM/register-oriented backend.
- `-stack` - uses the stack backend.
- `-sscp` - enables sparse simple constant propagation.
- `-uce` - enables useless code elimination.
- `-no-regalloc` - disables ARM register allocation where supported.

### Compiler Output Files

The compiler writes output files with fixed names in the project root:

- `CFGOutput.ll`: generated LLVM IR output.
- `CFGOutput.s`: generated ARM assembly output.
- `pretty.json`: generated JSON/pretty output when that compiler path is used.

These files are overwritten each time the compiler runs. The benchmark scripts copy them into per-test folders under `target` so individual runs are preserved.

### Note about Scripts

There are a bunch of different scripts present in this project's root directory. They are listed as follows, but you can find a better explanation of them in Scripts.md. Most of these will take the absolute path of either a .mini file or a folder of benchmarks. Here is the list: 

- `testOne.ps1`: Runs a .mini file through LLVM, compiles with clang, then runs it.
- `testScript.ps1`: Runs each .mini file in the benchmarks folder through LLVM, compiles with clang, then runs it and compares the output to the expected.
- `createCFG.ps1`: Creates but does not run the CFG of the .mini file of the given absolute path.
- `createARM.ps1`: Create an assembly file (and runtime file) when given a .mini file.
- `testArm.ps1`: When run in an environment with gcc and the proper options, it will run and test each benchmark after compiling it as assembly code. 