define i64 @function(i64 %n)
{
LU1:
	%u2 = icmp sle i64 %n, 0
	br i1 %u2, label %LU2, label %LU3
LU2:
	ret i64 0
LU3:
	br label %LU4
LU4:
	br label %LU5
LU5:
	%u3 = phi i64 [0, %LU4], [%u8, %LU6]
	%u4 = phi i64 [%n, %LU4], [%u4, %LU6]
	%u5 = mul i64 %u4, %u4
	%u6 = icmp slt i64 %u3, %u5
	br i1 %u6, label %LU6, label %LU7
LU6:
	%u7 = add i64 %u3, %u4
	call void @printInt(i64 %u7)
	%u8 = add i64 %u3, 1
	br label %LU5
LU7:
	%u9 = sub i64 %u4, 1
	%u10 = call i64 @function(i64 %u9)
	ret i64 %u10
}

define i64 @main()
{
LU9:
	%u11 = call i64 @readInt()
	call i64 @function(i64 %u11)
	call void @printlnInt(i64 0)
	ret i64 0
}

declare i8* @malloc(i64)
declare void @free(i8*)
declare void @printInt(i64)
declare void @printlnInt(i64)
declare i64 @readInt()
