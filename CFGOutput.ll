define i64 @function(i64 %n)
{
LU1:
	%r2 = icmp sle i64 %n, 0
	br i1 %r2, label %LU2, label %LU3
LU2:
	ret i64 0
LU3:
	br label %LU4
LU4:
	br label %LU5
LU5:
	%r3 = phi i64 [0, %LU4], [%r8, %LU6]
	%r5 = mul i64 %n, %n
	%r6 = icmp slt i64 %r3, %r5
	br i1 %r6, label %LU6, label %LU7
LU6:
	%r7 = add i64 %r3, %n
	call void @printInt(i64 %r7)
	%r8 = add i64 %r3, 1
	br label %LU5
LU7:
	%r9 = sub i64 %n, 1
	%r10 = call i64 @function(i64 %r9)
	ret i64 %r10
}

define i64 @main()
{
LU9:
	%r11 = call i64 @readInt()
	call i64 @function(i64 %r11)
	call void @printlnInt(i64 0)
	ret i64 0
}

declare i8* @malloc(i64)
declare void @free(i8*)
declare void @printInt(i64)
declare void @printlnInt(i64)
declare i64 @readInt()
