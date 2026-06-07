define i64 @main()
{
LU1:
	%x = alloca i64
	store i64 17, i64* %x
	%u1 = load i64, i64* %x
	call void @printInt(i64 %u1)
	ret i64 0
}

declare i8* @malloc(i64)
declare void @free(i8*)
declare void @printInt(i64)
declare void @printlnInt(i64)
declare i64 @readInt()
