define i64 @main()
{
LU1:
	%u0 = icmp ne i64 1, 0
	br i1 %u0, label %LU2, label %LU3
LU2:
	br label %LU4
LU4:
	%u1 = phi i64 [21, %LU2], [17, %LU3]
	call void @printInt(i64 %u1)
	ret i64 0
LU3:
	br label %LU4
}

declare i8* @malloc(i64)
declare void @free(i8*)
declare void @printInt(i64)
declare void @printlnInt(i64)
declare i64 @readInt()
