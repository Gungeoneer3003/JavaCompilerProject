define i64 @function(i64 %n)
{
LU1:
	%_P_n = alloca i64
	store i64 %n, i64* %_P_n
	%i = alloca i64
	%j = alloca i64
	%u4 = load i64, i64* %_P_n
	%u5 = icmp sle i64 %u4, 0
	br i1 %u5, label %LU2, label %LU3
LU2:
	ret i64 0
LU3:
	br label %LU4
LU4:
	store i64 0, i64* %i
	br label %LU5
LU5:
	%u6 = load i64, i64* %i
	%u7 = load i64, i64* %_P_n
	%u8 = load i64, i64* %_P_n
	%u9 = mul i64 %u7, %u8
	%u10 = icmp slt i64 %u6, %u9
	br i1 %u10, label %LU6, label %LU7
LU6:
	%u11 = load i64, i64* %i
	%u12 = load i64, i64* %_P_n
	%u13 = add i64 %u11, %u12
	store i64 %u13, i64* %j
	%u14 = load i64, i64* %j
	call void @printInt(i64 %u14)
	%u15 = load i64, i64* %i
	%u16 = add i64 %u15, 1
	store i64 %u16, i64* %i
	br label %LU5
LU7:
	%u17 = load i64, i64* %_P_n
	%u18 = sub i64 %u17, 1
	%u19 = call i64 @function(i64 %u18)
	ret i64 %u19
}

define i64 @main()
{
LU9:
	%num = alloca i64
	%u21 = call i64 @readInt()
	store i64 %u21, i64* %num
	%u22 = load i64, i64* %num
	call i64 @function(i64 %u22)
	call void @printlnInt(i64 0)
	ret i64 0
}

declare i8* @malloc(i64)
declare void @free(i8*)
declare void @printInt(i64)
declare void @printlnInt(i64)
declare i64 @readInt()
