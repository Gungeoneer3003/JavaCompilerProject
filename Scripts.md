### Root Test Scripts

Here is a list of each of the test scripts, including what they do and how to use them. If you're using a Windows machine (probably not) and it blocks `.ps1` files, then you can run the scripts with:

```powershell
powershell -ExecutionPolicy Bypass -File .\scriptName.ps1
```

In WSL, use:

```bash
pwsh -File ./scriptName.ps1
```

#### 1. `testOne.ps1`

Runs one `.mini` file through the LLVM path, compiles it with `clang`, and runs the resulting executable.

Example:

```powershell
.\testOne.ps1 -MiniFile "C:\absolute\path\to\program.mini" -Backend register
```

Optional flags:

- `-Backend stack` or `-Backend register`: chooses which backend the compiler should use. Defaults to `register`.
- `-SSCP`: enables sparse simple constant propagation.
- `-UCE`: enables useless code elimination.
- `-InputFile "C:\absolute\path\to\input"`: provides stdin for programs that call `read`.

Outputs:

- Compiler LLVM output: `CFGOutput.ll`
- Executable: `target\one-test.exe`

#### 2. `testScript.ps1`

Runs all benchmark folders under `src\main\resources\benchmarks` through the LLVM path, compiles each benchmark with `clang`, runs it, and compares stdout to the expected output file.

Example:

```powershell
.\testScript.ps1 -Backend register
```

Optional flags:

- `-Backend stack` or `-Backend register`: chooses which backend the compiler should use. Defaults to `register`.
- `-SSCP`: enables sparse simple constant propagation.
- `-UCE`: enables useless code elimination.
- `-IncludeLonger`: also runs each benchmark's `input.longer` case when present.
- `-RunTimeoutSeconds 15`: changes the timeout for each compiled benchmark executable. Defaults to 15 seconds.

Outputs:

- Per-benchmark run folders: `target\benchmark-runs\<benchmark-name>`
- Saved LLVM output: `target\benchmark-runs\<benchmark-name>\<benchmark-name>.ll`
- Executable: `target\benchmark-runs\<benchmark-name>\<benchmark-name>.exe`
- Captured stdout/stderr files for compiler, clang, and program runs

#### 3. `createARM.ps1`

Generates ARM assembly for one `.mini` file and copies the assembly plus runtime into `target\armDemo`.

Example:

```powershell
.\createARM.ps1 -MiniFile "C:\absolute\path\to\program.mini" -RegAlloc
```

Optional flags:

- `-RegAlloc`: generates ARM assembly with register allocation enabled.
- `-NoRegAlloc`: generates ARM assembly with register allocation disabled. The output assembly name ends in `NRA.s`.

Outputs:

- Assembly: `target\armDemo\<input-name>.s`
- Assembly without register allocation: `target\armDemo\<input-name>NRA.s`
- Runtime copy: `target\armDemo\miniRuntime.c`
- The compiler also writes root-level `CFGOutput.s` and `CFGOutput.ll`

#### 4. `createCFG.ps1`

Runs one `.mini` file through the LLVM/CFG path and compiles the generated LLVM IR with `clang`.

Example:

```powershell
.\createCFG.ps1 -MiniFile "C:\absolute\path\to\program.mini" -Backend register
```

Optional flags:

- `-Backend stack` or `-Backend register`: chooses which backend the compiler should use. Defaults to `register`.
- `-SSCP`: enables sparse simple constant propagation.
- `-UCE`: enables useless code elimination.
- `-InputFile "C:\absolute\path\to\input"`: provides stdin for programs that call `read`.

Outputs:

- Compiler LLVM output: `CFGOutput.ll`
- Compiler ARM output may also be refreshed: `CFGOutput.s`
- Executable: `target\one-test.exe`

#### 5. `testArm.ps1`

Runs all benchmark folders through the ARM backend. On WSL, it uses `aarch64-linux-gnu-gcc` and `qemu-aarch64` by default.

WSL example:

```bash
/snap/bin/pwsh -File ./testArm.ps1
```

Generation-only example:

```powershell
.\testArm.ps1 -GenerateOnly
```

Optional flags:

- `-Backend register`, `-Backend stack`, or `-Backend both`: chooses which backend or backends to test. Defaults to `register`.
- `-SSCP`: enables sparse simple constant propagation.
- `-UCE`: enables useless code elimination.
- `-NoRegAlloc`: disables ARM register allocation when generating ARM assembly.
- `-IncludeLonger`: also runs each benchmark's `input.longer` case when present.
- `-GenerateOnly`: only generates and saves ARM assembly; it does not compile with GCC or run the executable.
- `-NoOptimizationPrompts`: skips the interactive SSCP/UCE prompts and uses only the flags supplied on the command line.
- `-RunTimeoutSeconds 15`: changes the timeout for each compiled ARM benchmark executable. Defaults to 15 seconds.

When run interactively, this script prompts for SSCP and UCE unless those switches are already supplied or `-NoOptimizationPrompts` is used.

Outputs:

- Per-benchmark ARM run folders: `target\arm-benchmark-runs\<benchmark-name>-<backend>`
- Saved assembly: `target\arm-benchmark-runs\<benchmark-name>-<backend>\<benchmark-name>.s`
- Executable: `target\arm-benchmark-runs\<benchmark-name>-<backend>\<benchmark-name>`
- Captured stdout/stderr files for compiler, GCC, and program runs
