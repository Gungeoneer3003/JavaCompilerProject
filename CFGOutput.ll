%struct.simple = type {i64}
%struct.foo = type {i64, i64, %struct.simple*}
@globalfoo = common global %struct.foo* null, align 4
define void @tailrecursive(i64 %num)
{
LU1:
	%_P_num = alloca i64
	store i64 %num, i64* %_P_num
	%u4 = load i64, i64* %_P_num
	%u5 = icmp sle i64 %u4, 0
	br i1 %u5, label %LU2, label %LU3
LU2:
	ret void
LU3:
	br label %LU4
LU4:
	%u6 = load i64, i64* %_P_num
	%u7 = sub i64 %u6, 1
	call void @tailrecursive(i64 %u7)
	ret void
}

define i64 @add(i64 %x, i64 %y)
{
LU6:
	%_P_x = alloca i64
	store i64 %x, i64* %_P_x
	%_P_y = alloca i64
	store i64 %y, i64* %_P_y
	%u12 = load i64, i64* %_P_x
	%u13 = load i64, i64* %_P_y
	%u14 = add i64 %u12, %u13
	ret i64 %u14
}

define void @domath(i64 %num)
{
LU8:
	%_P_num = alloca i64
	store i64 %num, i64* %_P_num
	%math1 = alloca %struct.foo*
	%math2 = alloca %struct.foo*
	%tmp = alloca i64
	%u20 = call i8* @malloc(i64 24)
	%u21 = bitcast i8* %u20 to %struct.foo*
	store %struct.foo* %u21, %struct.foo** %math1
	%u22 = call i8* @malloc(i64 8)
	%u23 = bitcast i8* %u22 to %struct.simple*
	%u24 = load %struct.foo*, %struct.foo** %math1
	%u25 = getelementptr %struct.foo, %struct.foo* %u24, i32 0, i32 2
	store %struct.simple* %u23, %struct.simple** %u25
	%u26 = call i8* @malloc(i64 24)
	%u27 = bitcast i8* %u26 to %struct.foo*
	store %struct.foo* %u27, %struct.foo** %math2
	%u28 = call i8* @malloc(i64 8)
	%u29 = bitcast i8* %u28 to %struct.simple*
	%u30 = load %struct.foo*, %struct.foo** %math2
	%u31 = getelementptr %struct.foo, %struct.foo* %u30, i32 0, i32 2
	store %struct.simple* %u29, %struct.simple** %u31
	%u32 = load i64, i64* %_P_num
	%u33 = load %struct.foo*, %struct.foo** %math1
	%u34 = getelementptr %struct.foo, %struct.foo* %u33, i32 0, i32 0
	store i64 %u32, i64* %u34
	%u35 = load %struct.foo*, %struct.foo** %math2
	%u36 = getelementptr %struct.foo, %struct.foo* %u35, i32 0, i32 0
	store i64 3, i64* %u36
	%u37 = load %struct.foo*, %struct.foo** %math1
	%u38 = getelementptr %struct.foo, %struct.foo* %u37, i32 0, i32 0
	%u39 = load i64, i64* %u38
	%u40 = load %struct.foo*, %struct.foo** %math1
	%u41 = getelementptr %struct.foo, %struct.foo* %u40, i32 0, i32 2
	%u42 = load %struct.simple*, %struct.simple** %u41
	%u43 = getelementptr %struct.simple, %struct.simple* %u42, i32 0, i32 0
	store i64 %u39, i64* %u43
	%u44 = load %struct.foo*, %struct.foo** %math2
	%u45 = getelementptr %struct.foo, %struct.foo* %u44, i32 0, i32 0
	%u46 = load i64, i64* %u45
	%u47 = load %struct.foo*, %struct.foo** %math2
	%u48 = getelementptr %struct.foo, %struct.foo* %u47, i32 0, i32 2
	%u49 = load %struct.simple*, %struct.simple** %u48
	%u50 = getelementptr %struct.simple, %struct.simple* %u49, i32 0, i32 0
	store i64 %u46, i64* %u50
	br label %LU9
LU9:
	%u51 = load i64, i64* %_P_num
	%u52 = icmp sgt i64 %u51, 0
	br i1 %u52, label %LU10, label %LU11
LU10:
	%u53 = load %struct.foo*, %struct.foo** %math1
	%u54 = getelementptr %struct.foo, %struct.foo* %u53, i32 0, i32 0
	%u55 = load i64, i64* %u54
	%u56 = load %struct.foo*, %struct.foo** %math2
	%u57 = getelementptr %struct.foo, %struct.foo* %u56, i32 0, i32 0
	%u58 = load i64, i64* %u57
	%u59 = mul i64 %u55, %u58
	store i64 %u59, i64* %tmp
	%u60 = load i64, i64* %tmp
	%u61 = load %struct.foo*, %struct.foo** %math1
	%u62 = getelementptr %struct.foo, %struct.foo* %u61, i32 0, i32 2
	%u63 = load %struct.simple*, %struct.simple** %u62
	%u64 = getelementptr %struct.simple, %struct.simple* %u63, i32 0, i32 0
	%u65 = load i64, i64* %u64
	%u66 = mul i64 %u60, %u65
	%u67 = load %struct.foo*, %struct.foo** %math2
	%u68 = getelementptr %struct.foo, %struct.foo* %u67, i32 0, i32 0
	%u69 = load i64, i64* %u68
	%u70 = sdiv i64 %u66, %u69
	store i64 %u70, i64* %tmp
	%u71 = load %struct.foo*, %struct.foo** %math2
	%u72 = getelementptr %struct.foo, %struct.foo* %u71, i32 0, i32 2
	%u73 = load %struct.simple*, %struct.simple** %u72
	%u74 = getelementptr %struct.simple, %struct.simple* %u73, i32 0, i32 0
	%u75 = load i64, i64* %u74
	%u76 = load %struct.foo*, %struct.foo** %math1
	%u77 = getelementptr %struct.foo, %struct.foo* %u76, i32 0, i32 0
	%u78 = load i64, i64* %u77
	%u79 = call i64 @add(i64 %u75, i64 %u78)
	store i64 %u79, i64* %tmp
	%u80 = load %struct.foo*, %struct.foo** %math2
	%u81 = getelementptr %struct.foo, %struct.foo* %u80, i32 0, i32 0
	%u82 = load i64, i64* %u81
	%u83 = load %struct.foo*, %struct.foo** %math1
	%u84 = getelementptr %struct.foo, %struct.foo* %u83, i32 0, i32 0
	%u85 = load i64, i64* %u84
	%u86 = sub i64 %u82, %u85
	store i64 %u86, i64* %tmp
	%u87 = load i64, i64* %_P_num
	%u88 = sub i64 %u87, 1
	store i64 %u88, i64* %_P_num
	br label %LU9
LU11:
	%u89 = load %struct.foo*, %struct.foo** %math1
	%u90 = bitcast %struct.foo* %u89 to i8*
	call void @free(i8* %u90)
	%u91 = load %struct.foo*, %struct.foo** %math2
	%u92 = bitcast %struct.foo* %u91 to i8*
	call void @free(i8* %u92)
	ret void
}

define void @objinstantiation(i64 %num)
{
LU13:
	%_P_num = alloca i64
	store i64 %num, i64* %_P_num
	%tmp = alloca %struct.foo*
	br label %LU14
LU14:
	%u96 = load i64, i64* %_P_num
	%u97 = icmp sgt i64 %u96, 0
	br i1 %u97, label %LU15, label %LU16
LU15:
	%u98 = call i8* @malloc(i64 24)
	%u99 = bitcast i8* %u98 to %struct.foo*
	store %struct.foo* %u99, %struct.foo** %tmp
	%u100 = load %struct.foo*, %struct.foo** %tmp
	%u101 = bitcast %struct.foo* %u100 to i8*
	call void @free(i8* %u101)
	%u102 = load i64, i64* %_P_num
	%u103 = sub i64 %u102, 1
	store i64 %u103, i64* %_P_num
	br label %LU14
LU16:
	ret void
}

define i64 @ackermann(i64 %m, i64 %n)
{
LU18:
	%_P_m = alloca i64
	store i64 %m, i64* %_P_m
	%_P_n = alloca i64
	store i64 %n, i64* %_P_n
	%u108 = load i64, i64* %_P_m
	%u109 = icmp eq i64 %u108, 0
	br i1 %u109, label %LU19, label %LU20
LU19:
	%u110 = load i64, i64* %_P_n
	%u111 = add i64 %u110, 1
	ret i64 %u111
LU20:
	br label %LU21
LU21:
	%u112 = load i64, i64* %_P_n
	%u113 = icmp eq i64 %u112, 0
	br i1 %u113, label %LU22, label %LU23
LU22:
	%u114 = load i64, i64* %_P_m
	%u115 = sub i64 %u114, 1
	%u116 = call i64 @ackermann(i64 %u115, i64 1)
	ret i64 %u116
LU23:
	%u117 = load i64, i64* %_P_m
	%u118 = sub i64 %u117, 1
	%u119 = load i64, i64* %_P_m
	%u120 = load i64, i64* %_P_n
	%u121 = sub i64 %u120, 1
	%u122 = call i64 @ackermann(i64 %u119, i64 %u121)
	%u123 = call i64 @ackermann(i64 %u118, i64 %u122)
	ret i64 %u123
}

define i64 @main()
{
LU26:
	%a = alloca i64
	%b = alloca i64
	%c = alloca i64
	%d = alloca i64
	%e = alloca i64
	%u129 = call i64 @readInt()
	store i64 %u129, i64* %a
	%u130 = call i64 @readInt()
	store i64 %u130, i64* %b
	%u131 = call i64 @readInt()
	store i64 %u131, i64* %c
	%u132 = call i64 @readInt()
	store i64 %u132, i64* %d
	%u133 = call i64 @readInt()
	store i64 %u133, i64* %e
	%u134 = load i64, i64* %a
	call void @tailrecursive(i64 %u134)
	%u135 = load i64, i64* %a
	call void @printlnInt(i64 %u135)
	%u136 = load i64, i64* %b
	call void @domath(i64 %u136)
	%u137 = load i64, i64* %b
	call void @printlnInt(i64 %u137)
	%u138 = load i64, i64* %c
	call void @objinstantiation(i64 %u138)
	%u139 = load i64, i64* %c
	call void @printlnInt(i64 %u139)
	%u140 = load i64, i64* %d
	%u141 = load i64, i64* %e
	%u142 = call i64 @ackermann(i64 %u140, i64 %u141)
	call void @printlnInt(i64 %u142)
	ret i64 0
}

declare i8* @malloc(i64)
declare void @free(i8*)
declare void @printInt(i64)
declare void @printlnInt(i64)
declare i64 @readInt()
