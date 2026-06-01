@y = common global i64 0, align 4
define void @foo(i64 %x)
{
LU1:
	call void @printInt(i64 96)
	call void @printInt(i64 4)
	call void @printInt(i64 7)
	call void @printInt(i64 28)
	%u11 = sdiv i64 4, 0
	call void @printInt(i64 %u11)
	%u12 = call i64 @readInt()
	%u13 = add i64 %u12, 1
	call void @printInt(i64 %u13)
	ret void
}

define i64 @bar(i64 %x, i64 %y)
{
LU3:
	%u18 = icmp sgt i64 %x, %y
	br i1 %u18, label %LU4, label %LU5
LU4:
	br label %LU6
LU6:
	ret i64 5
LU5:
	br label %LU6
}

define i64 @baz(i64 %x, i64 %y)
{
LU8:
	%u26 = icmp sgt i64 %x, %y
	br i1 %u26, label %LU9, label %LU10
LU9:
	br label %LU11
LU11:
	br i1 1, label %LU12, label %LU13
LU12:
	call void @printlnInt(i64 1)
	br label %LU14
LU14:
	br i1 0, label %LU15, label %LU16
LU15:
	call void @printlnInt(i64 3)
	br label %LU17
LU17:
	ret i64 0
LU16:
	call void @printlnInt(i64 4)
	br label %LU17
LU13:
	call void @printlnInt(i64 2)
	br label %LU14
LU10:
	br label %LU11
}

define void @fbool(i64 %b)
{
LU19:
	ret void
}

define i64 @quux(i64 %x, i64 %y)
{
LU21:
	%u48 = icmp sgt i64 %x, %y
	br i1 %u48, label %LU22, label %LU23
LU22:
	br label %LU24
LU24:
	call void @fbool(i64 0)
	call void @fbool(i64 1)
	call void @fbool(i64 1)
	call void @fbool(i64 1)
	call void @fbool(i64 0)
	call void @fbool(i64 0)
	call void @fbool(i64 1)
	call void @fbool(i64 1)
	ret i64 0
LU23:
	br label %LU24
}

define i64 @quux2(i64 %x, i64 %y)
{
LU26:
	%u71 = icmp sgt i64 %x, %y
	br i1 %u71, label %LU27, label %LU28
LU27:
	br label %LU29
LU29:
	call void @fbool(i64 0)
	call void @fbool(i64 1)
	call void @fbool(i64 1)
	call void @fbool(i64 1)
	call void @fbool(i64 0)
	call void @fbool(i64 0)
	call void @fbool(i64 1)
	call void @fbool(i64 1)
	ret i64 0
LU28:
	br label %LU29
}

define i64 @flrgrl(i64 %x, i64 %y)
{
LU31:
	%u95 = icmp sgt i64 %x, %y
	br i1 %u95, label %LU32, label %LU33
LU32:
	br label %LU34
LU34:
	ret i64 4
LU33:
	br label %LU34
}

define i64 @blergh()
{
LU36:
	br i1 1, label %LU37, label %LU38
LU37:
	br label %LU39
LU39:
	%u100 = phi i64 [3, %LU37], [1, %LU38]
	ret i64 %u100
LU38:
	br label %LU39
}

define i64 @main()
{
LU41:
	ret i64 0
}

declare i8* @malloc(i64)
declare void @free(i8*)
declare void @printInt(i64)
declare void @printlnInt(i64)
declare i64 @readInt()
