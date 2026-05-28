define i64 @main()
{
LU1:
	br label %LU2
LU2:
	%u0 = phi i64 [0, %LU1], [%u6, %LU7]
	%u3 = phi i64 [0, %LU1], [%u7, %LU7]
	%u1 = icmp slt i64 %u0, 3
	br i1 %u1, label %LU3, label %LU4
LU3:
	%u2 = icmp eq i64 %u0, 1
	br i1 %u2, label %LU5, label %LU6
LU5:
	br label %LU7
LU7:
	%u7 = phi i64 [7, %LU5], [%u4, %LU6]
	%u6 = add i64 %u0, 1
	br label %LU2
LU6:
	%u4 = add i64 %u3, 1
	br label %LU7
LU4:
	call void @printInt(i64 %u3)
	ret i64 0
}

declare i8* @malloc(i64)
declare void @free(i8*)
declare void @printInt(i64)
declare void @printlnInt(i64)
declare i64 @readInt()
