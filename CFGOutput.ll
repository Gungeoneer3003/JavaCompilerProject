%struct.simple = type {i64}
%struct.foo = type {i64, i64, %struct.simple*}
@globalfoo = common global %struct.foo* null, align 4
define void @tailrecursive(i64 %num)
{
LU1:
	%u4 = icmp sle i64 %num, 0
	br i1 %u4, label %LU2, label %LU3
LU2:
	ret void
LU3:
	br label %LU4
LU4:
	%u5 = sub i64 %num, 1
	call void @tailrecursive(i64 %u5)
	ret void
}

define i64 @add(i64 %x, i64 %y)
{
LU6:
	%u10 = add i64 %x, %y
	ret i64 %u10
}

define void @domath(i64 %num)
{
LU8:
	%u13 = call i8* @malloc(i64 24)
	%u14 = bitcast i8* %u13 to %struct.foo*
	%u15 = call i8* @malloc(i64 8)
	%u16 = bitcast i8* %u15 to %struct.simple*
	%u17 = getelementptr %struct.foo, %struct.foo* %u14, i32 0, i32 2
	store %struct.simple* %u16, %struct.simple** %u17
	%u18 = call i8* @malloc(i64 24)
	%u19 = bitcast i8* %u18 to %struct.foo*
	%u20 = call i8* @malloc(i64 8)
	%u21 = bitcast i8* %u20 to %struct.simple*
	%u22 = getelementptr %struct.foo, %struct.foo* %u19, i32 0, i32 2
	store %struct.simple* %u21, %struct.simple** %u22
	%u23 = getelementptr %struct.foo, %struct.foo* %u14, i32 0, i32 0
	store i64 %num, i64* %u23
	%u24 = getelementptr %struct.foo, %struct.foo* %u19, i32 0, i32 0
	store i64 3, i64* %u24
	%u25 = getelementptr %struct.foo, %struct.foo* %u14, i32 0, i32 0
	%u26 = load i64, i64* %u25
	%u27 = getelementptr %struct.foo, %struct.foo* %u14, i32 0, i32 2
	%u28 = load %struct.simple*, %struct.simple** %u27
	%u29 = getelementptr %struct.simple, %struct.simple* %u28, i32 0, i32 0
	store i64 %u26, i64* %u29
	%u30 = getelementptr %struct.foo, %struct.foo* %u19, i32 0, i32 0
	%u31 = load i64, i64* %u30
	%u32 = getelementptr %struct.foo, %struct.foo* %u19, i32 0, i32 2
	%u33 = load %struct.simple*, %struct.simple** %u32
	%u34 = getelementptr %struct.simple, %struct.simple* %u33, i32 0, i32 0
	store i64 %u31, i64* %u34
	br label %LU9
LU9:
	%u35 = phi i64 [%num, %LU8], [%u64, %LU10]
	%u36 = icmp sgt i64 %u35, 0
	br i1 %u36, label %LU10, label %LU11
LU10:
	%u38 = getelementptr %struct.foo, %struct.foo* %u14, i32 0, i32 0
	%u39 = load i64, i64* %u38
	%u41 = getelementptr %struct.foo, %struct.foo* %u19, i32 0, i32 0
	%u42 = load i64, i64* %u41
	%u43 = mul i64 %u39, %u42
	%u44 = getelementptr %struct.foo, %struct.foo* %u14, i32 0, i32 2
	%u45 = load %struct.simple*, %struct.simple** %u44
	%u46 = getelementptr %struct.simple, %struct.simple* %u45, i32 0, i32 0
	%u47 = load i64, i64* %u46
	%u48 = mul i64 %u43, %u47
	%u49 = getelementptr %struct.foo, %struct.foo* %u19, i32 0, i32 0
	%u50 = load i64, i64* %u49
	%u51 = sdiv i64 %u48, %u50
	%u52 = getelementptr %struct.foo, %struct.foo* %u19, i32 0, i32 2
	%u53 = load %struct.simple*, %struct.simple** %u52
	%u54 = getelementptr %struct.simple, %struct.simple* %u53, i32 0, i32 0
	%u55 = load i64, i64* %u54
	%u56 = getelementptr %struct.foo, %struct.foo* %u14, i32 0, i32 0
	%u57 = load i64, i64* %u56
	%u58 = call i64 @add(i64 %u55, i64 %u57)
	%u59 = getelementptr %struct.foo, %struct.foo* %u19, i32 0, i32 0
	%u60 = load i64, i64* %u59
	%u61 = getelementptr %struct.foo, %struct.foo* %u14, i32 0, i32 0
	%u62 = load i64, i64* %u61
	%u63 = sub i64 %u60, %u62
	%u64 = sub i64 %u35, 1
	br label %LU9
LU11:
	%u65 = bitcast %struct.foo* %u14 to i8*
	call void @free(i8* %u65)
	%u66 = bitcast %struct.foo* %u19 to i8*
	call void @free(i8* %u66)
	ret void
}

define void @objinstantiation(i64 %num)
{
LU13:
	br label %LU14
LU14:
	%u69 = phi i64 [%num, %LU13], [%u74, %LU15]
	%u70 = icmp sgt i64 %u69, 0
	br i1 %u70, label %LU15, label %LU16
LU15:
	%u71 = call i8* @malloc(i64 24)
	%u72 = bitcast i8* %u71 to %struct.foo*
	%u73 = bitcast %struct.foo* %u72 to i8*
	call void @free(i8* %u73)
	%u74 = sub i64 %u69, 1
	br label %LU14
LU16:
	ret void
}

define i64 @ackermann(i64 %m, i64 %n)
{
LU18:
	%u79 = icmp eq i64 %m, 0
	br i1 %u79, label %LU19, label %LU20
LU19:
	%u80 = add i64 %n, 1
	ret i64 %u80
LU20:
	br label %LU21
LU21:
	%u81 = icmp eq i64 %n, 0
	br i1 %u81, label %LU22, label %LU23
LU22:
	%u82 = sub i64 %m, 1
	%u83 = call i64 @ackermann(i64 %u82, i64 1)
	ret i64 %u83
LU23:
	%u84 = sub i64 %m, 1
	%u85 = sub i64 %n, 1
	%u86 = call i64 @ackermann(i64 %m, i64 %u85)
	%u87 = call i64 @ackermann(i64 %u84, i64 %u86)
	ret i64 %u87
}

define i64 @main()
{
LU26:
	%u88 = call i64 @readInt()
	%u89 = call i64 @readInt()
	%u90 = call i64 @readInt()
	%u91 = call i64 @readInt()
	%u92 = call i64 @readInt()
	call void @tailrecursive(i64 %u88)
	call void @printlnInt(i64 %u88)
	call void @domath(i64 %u89)
	call void @printlnInt(i64 %u89)
	call void @objinstantiation(i64 %u90)
	call void @printlnInt(i64 %u90)
	%u93 = call i64 @ackermann(i64 %u91, i64 %u92)
	call void @printlnInt(i64 %u93)
	ret i64 0
}

declare i8* @malloc(i64)
declare void @free(i8*)
declare void @printInt(i64)
declare void @printlnInt(i64)
declare i64 @readInt()
