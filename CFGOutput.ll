define i64 @main()
{
LU1:
	%u0 = icmp slt i64 1, 2
	br i1 %u0, label %LU2, label %LU3
LU2:
	%u1 = add i64 2, 3
	br label %LU4
LU4:
	%u2 = phi i64 [%u1, %LU2], [5, %LU3]
	%u3 = add i64 %u2, 1
	call void @printlnInt(i64 %u3)
	ret i64 0
LU3:
	br label %LU4
}

declare i8* @malloc(i64)
declare void @free(i8*)
declare void @printInt(i64)
declare void @printlnInt(i64)
declare i64 @readInt()
