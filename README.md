For M2:  
After specifying a .mini file in the configurations, you can then run MiniCompiler.java to create CFGOutput.ll.  
Then, using this new file, you can then run the following command to compile the program using clang:  
&emsp;clang CFGOutput.ll src\main\resources\mini_runtime.c -o target\mixed.exe  
At which point, you can then run the executable from the root directory using:  
&emsp;./target/mixed.exe