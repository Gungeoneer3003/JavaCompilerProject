For M2:  
After specifying a .mini file in the configurations, you can then run MiniCompiler.java to create CFGOutput.ll.  
Then, using this new file, you can then run the following command to compile the program using clang:  
&emsp;clang CFGOutput.ll src\main\resources\mini_runtime.c -o target\mixed.exe  
At which point, you can then run the executable from the root directory using:  
&emsp;./target/mixed.exe


For M3:  
AI Usage: The AI Codex was used to make a test script for which to run the benchmarks quickly and efficiently.  
The test script has been named testScript.ps1