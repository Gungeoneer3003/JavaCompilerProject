%struct.node = type {i64, %struct.node*}
%struct.tnode = type {i64, %struct.tnode*, %struct.tnode*}
%struct.i = type {i64}
%struct.myCopy = type {i64}
@a = common global i64 0, align 4
@b = common global i64 0, align 4
@i = common global %struct.i* null, align 4
define %struct.node* @concatLists(%struct.node* %first, %struct.node* %second)
{
LU1:
	%u10 = icmp eq %struct.node* %first, null
	br i1 %u10, label %LU2, label %LU3
LU2:
	ret %struct.node* %second
LU3:
	br label %LU4
LU4:
	br label %LU5
LU5:
	%u11 = phi %struct.node* [%first, %LU4], [%u16, %LU6]
	%u12 = getelementptr %struct.node, %struct.node* %u11, i32 0, i32 1
	%u13 = load %struct.node*, %struct.node** %u12
	%u14 = icmp ne %struct.node* %u13, null
	br i1 %u14, label %LU6, label %LU7
LU6:
	%u15 = getelementptr %struct.node, %struct.node* %u11, i32 0, i32 1
	%u16 = load %struct.node*, %struct.node** %u15
	br label %LU5
LU7:
	%u18 = getelementptr %struct.node, %struct.node* %u11, i32 0, i32 1
	store %struct.node* %second, %struct.node** %u18
	ret %struct.node* %first
}

define %struct.node* @add(%struct.node* %list, i64 %toAdd)
{
LU9:
	%u24 = call i8* @malloc(i64 16)
	%u25 = bitcast i8* %u24 to %struct.node*
	%u26 = getelementptr %struct.node, %struct.node* %u25, i32 0, i32 0
	store i64 %toAdd, i64* %u26
	%u27 = getelementptr %struct.node, %struct.node* %u25, i32 0, i32 1
	store %struct.node* %list, %struct.node** %u27
	ret %struct.node* %u25
}

define i64 @size(%struct.node* %list)
{
LU11:
	%u30 = icmp eq %struct.node* %list, null
	br i1 %u30, label %LU12, label %LU13
LU12:
	ret i64 0
LU13:
	br label %LU14
LU14:
	%u31 = getelementptr %struct.node, %struct.node* %list, i32 0, i32 1
	%u32 = load %struct.node*, %struct.node** %u31
	%u33 = call i64 @size(%struct.node* %u32)
	%u34 = add i64 1, %u33
	ret i64 %u34
}

define i64 @get(%struct.node* %list, i64 %index)
{
LU16:
	%u39 = icmp eq i64 %index, 0
	br i1 %u39, label %LU17, label %LU18
LU17:
	%u40 = getelementptr %struct.node, %struct.node* %list, i32 0, i32 0
	%u41 = load i64, i64* %u40
	ret i64 %u41
LU18:
	br label %LU19
LU19:
	%u42 = getelementptr %struct.node, %struct.node* %list, i32 0, i32 1
	%u43 = load %struct.node*, %struct.node** %u42
	%u44 = sub i64 %index, 1
	%u45 = call i64 @get(%struct.node* %u43, i64 %u44)
	ret i64 %u45
}

define %struct.node* @pop(%struct.node* %list)
{
LU21:
	%u48 = getelementptr %struct.node, %struct.node* %list, i32 0, i32 1
	%u49 = load %struct.node*, %struct.node** %u48
	ret %struct.node* %u49
}

define void @printList(%struct.node* %list)
{
LU23:
	%u52 = icmp ne %struct.node* %list, null
	br i1 %u52, label %LU24, label %LU25
LU24:
	%u53 = getelementptr %struct.node, %struct.node* %list, i32 0, i32 0
	%u54 = load i64, i64* %u53
	call void @printlnInt(i64 %u54)
	%u55 = getelementptr %struct.node, %struct.node* %list, i32 0, i32 1
	%u56 = load %struct.node*, %struct.node** %u55
	call void @printList(%struct.node* %u56)
	br label %LU26
LU26:
	ret void
LU25:
	br label %LU26
}

define void @treeprint(%struct.tnode* %root)
{
LU28:
	%u59 = icmp ne %struct.tnode* %root, null
	br i1 %u59, label %LU29, label %LU30
LU29:
	%u60 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 1
	%u61 = load %struct.tnode*, %struct.tnode** %u60
	call void @treeprint(%struct.tnode* %u61)
	%u62 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 0
	%u63 = load i64, i64* %u62
	call void @printlnInt(i64 %u63)
	%u64 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 2
	%u65 = load %struct.tnode*, %struct.tnode** %u64
	call void @treeprint(%struct.tnode* %u65)
	br label %LU31
LU31:
	ret void
LU30:
	br label %LU31
}

define void @freeList(%struct.node* %list)
{
LU33:
	%u68 = icmp ne %struct.node* %list, null
	br i1 %u68, label %LU34, label %LU35
LU34:
	%u69 = getelementptr %struct.node, %struct.node* %list, i32 0, i32 1
	%u70 = load %struct.node*, %struct.node** %u69
	call void @freeList(%struct.node* %u70)
	%u71 = bitcast %struct.node* %list to i8*
	call void @free(i8* %u71)
	br label %LU36
LU36:
	ret void
LU35:
	br label %LU36
}

define void @freeTree(%struct.tnode* %root)
{
LU38:
	%u74 = icmp eq %struct.tnode* %root, null
	%u75 = xor i1 1, %u74
	br i1 %u75, label %LU39, label %LU40
LU39:
	%u76 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 1
	%u77 = load %struct.tnode*, %struct.tnode** %u76
	call void @freeTree(%struct.tnode* %u77)
	%u78 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 2
	%u79 = load %struct.tnode*, %struct.tnode** %u78
	call void @freeTree(%struct.tnode* %u79)
	%u80 = bitcast %struct.tnode* %root to i8*
	call void @free(i8* %u80)
	br label %LU41
LU41:
	ret void
LU40:
	br label %LU41
}

define %struct.node* @postOrder(%struct.tnode* %root)
{
LU43:
	%u83 = icmp ne %struct.tnode* %root, null
	br i1 %u83, label %LU44, label %LU45
LU44:
	%u84 = call i8* @malloc(i64 16)
	%u85 = bitcast i8* %u84 to %struct.node*
	%u86 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 0
	%u87 = load i64, i64* %u86
	%u88 = getelementptr %struct.node, %struct.node* %u85, i32 0, i32 0
	store i64 %u87, i64* %u88
	%u89 = getelementptr %struct.node, %struct.node* %u85, i32 0, i32 1
	store %struct.node* null, %struct.node** %u89
	%u90 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 1
	%u91 = load %struct.tnode*, %struct.tnode** %u90
	%u92 = call %struct.node* @postOrder(%struct.tnode* %u91)
	%u93 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 2
	%u94 = load %struct.tnode*, %struct.tnode** %u93
	%u95 = call %struct.node* @postOrder(%struct.tnode* %u94)
	%u96 = call %struct.node* @concatLists(%struct.node* %u92, %struct.node* %u95)
	%u97 = call %struct.node* @concatLists(%struct.node* %u96, %struct.node* %u85)
	ret %struct.node* %u97
LU45:
	br label %LU46
LU46:
	ret %struct.node* null
}

define %struct.tnode* @treeadd(%struct.tnode* %root, i64 %toAdd)
{
LU48:
	%u102 = icmp eq %struct.tnode* %root, null
	br i1 %u102, label %LU49, label %LU50
LU49:
	%u103 = call i8* @malloc(i64 24)
	%u104 = bitcast i8* %u103 to %struct.tnode*
	%u105 = getelementptr %struct.tnode, %struct.tnode* %u104, i32 0, i32 0
	store i64 %toAdd, i64* %u105
	%u106 = getelementptr %struct.tnode, %struct.tnode* %u104, i32 0, i32 1
	store %struct.tnode* null, %struct.tnode** %u106
	%u107 = getelementptr %struct.tnode, %struct.tnode* %u104, i32 0, i32 2
	store %struct.tnode* null, %struct.tnode** %u107
	ret %struct.tnode* %u104
LU50:
	br label %LU51
LU51:
	%u108 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 0
	%u109 = load i64, i64* %u108
	%u110 = icmp slt i64 %toAdd, %u109
	br i1 %u110, label %LU52, label %LU53
LU52:
	%u111 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 1
	%u112 = load %struct.tnode*, %struct.tnode** %u111
	%u113 = call %struct.tnode* @treeadd(%struct.tnode* %u112, i64 %toAdd)
	%u114 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 1
	store %struct.tnode* %u113, %struct.tnode** %u114
	br label %LU54
LU54:
	ret %struct.tnode* %root
LU53:
	%u115 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 2
	%u116 = load %struct.tnode*, %struct.tnode** %u115
	%u117 = call %struct.tnode* @treeadd(%struct.tnode* %u116, i64 %toAdd)
	%u118 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 2
	store %struct.tnode* %u117, %struct.tnode** %u118
	br label %LU54
}

define %struct.node* @quickSort(%struct.node* %list)
{
LU56:
	%u122 = call i64 @size(%struct.node* %list)
	%u123 = icmp sle i64 %u122, 1
	br i1 %u123, label %LU57, label %LU58
LU57:
	ret %struct.node* %list
LU58:
	br label %LU59
LU59:
	%u124 = call i64 @get(%struct.node* %list, i64 0)
	%u125 = call i64 @size(%struct.node* %list)
	%u126 = sub i64 %u125, 1
	%u127 = call i64 @get(%struct.node* %list, i64 %u126)
	%u128 = add i64 %u124, %u127
	%u129 = sdiv i64 %u128, 2
	br label %LU60
LU60:
	%u130 = phi %struct.node* [%list, %LU59], [%u145, %LU65]
	%u133 = phi i64 [0, %LU59], [%u147, %LU65]
	%u137 = phi %struct.node* [null, %LU59], [%u151, %LU65]
	%u140 = phi %struct.node* [null, %LU59], [%u149, %LU65]
	%u131 = icmp ne %struct.node* %u130, null
	br i1 %u131, label %LU61, label %LU62
LU61:
	%u134 = call i64 @get(%struct.node* %list, i64 %u133)
	%u136 = icmp sgt i64 %u134, %u129
	br i1 %u136, label %LU63, label %LU64
LU63:
	%u138 = call i64 @get(%struct.node* %list, i64 %u133)
	%u139 = call %struct.node* @add(%struct.node* %u137, i64 %u138)
	br label %LU65
LU65:
	%u149 = phi %struct.node* [%u140, %LU63], [%u142, %LU64]
	%u151 = phi %struct.node* [%u139, %LU63], [%u137, %LU64]
	%u144 = getelementptr %struct.node, %struct.node* %u130, i32 0, i32 1
	%u145 = load %struct.node*, %struct.node** %u144
	%u147 = add i64 %u133, 1
	br label %LU60
LU64:
	%u141 = call i64 @get(%struct.node* %list, i64 %u133)
	%u142 = call %struct.node* @add(%struct.node* %u140, i64 %u141)
	br label %LU65
LU62:
	call void @freeList(%struct.node* %list)
	%u152 = call %struct.node* @quickSort(%struct.node* %u140)
	%u153 = call %struct.node* @quickSort(%struct.node* %u137)
	%u154 = call %struct.node* @concatLists(%struct.node* %u152, %struct.node* %u153)
	ret %struct.node* %u154
}

define %struct.node* @quickSortMain(%struct.node* %list)
{
LU67:
	call void @printList(%struct.node* %list)
	%u157 = sub i64 0, 999
	call void @printlnInt(i64 %u157)
	call void @printList(%struct.node* %list)
	%u158 = sub i64 0, 999
	call void @printlnInt(i64 %u158)
	call void @printList(%struct.node* %list)
	%u159 = sub i64 0, 999
	call void @printlnInt(i64 %u159)
	ret %struct.node* null
}

define i64 @treesearch(%struct.tnode* %root, i64 %target)
{
LU69:
	%u164 = sub i64 0, 1
	call void @printlnInt(i64 %u164)
	%u165 = icmp ne %struct.tnode* %root, null
	br i1 %u165, label %LU70, label %LU80
LU70:
	%u166 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 0
	%u167 = load i64, i64* %u166
	%u168 = icmp eq i64 %u167, %target
	br i1 %u168, label %LU71, label %LU72
LU71:
	ret i64 1
LU72:
	br label %LU73
LU73:
	%u169 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 1
	%u170 = load %struct.tnode*, %struct.tnode** %u169
	%u171 = call i64 @treesearch(%struct.tnode* %u170, i64 %target)
	%u172 = icmp eq i64 %u171, 1
	br i1 %u172, label %LU74, label %LU75
LU74:
	ret i64 1
LU75:
	br label %LU76
LU76:
	%u173 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 2
	%u174 = load %struct.tnode*, %struct.tnode** %u173
	%u175 = call i64 @treesearch(%struct.tnode* %u174, i64 %target)
	%u176 = icmp eq i64 %u175, 1
	br i1 %u176, label %LU77, label %LU78
LU77:
	ret i64 1
LU78:
	ret i64 0
LU80:
	br label %LU81
LU81:
	ret i64 0
}

define %struct.node* @inOrder(%struct.tnode* %root)
{
LU83:
	%u179 = icmp ne %struct.tnode* %root, null
	br i1 %u179, label %LU84, label %LU85
LU84:
	%u180 = call i8* @malloc(i64 16)
	%u181 = bitcast i8* %u180 to %struct.node*
	%u182 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 0
	%u183 = load i64, i64* %u182
	%u184 = getelementptr %struct.node, %struct.node* %u181, i32 0, i32 0
	store i64 %u183, i64* %u184
	%u185 = getelementptr %struct.node, %struct.node* %u181, i32 0, i32 1
	store %struct.node* null, %struct.node** %u185
	%u186 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 1
	%u187 = load %struct.tnode*, %struct.tnode** %u186
	%u188 = call %struct.node* @inOrder(%struct.tnode* %u187)
	%u189 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 2
	%u190 = load %struct.tnode*, %struct.tnode** %u189
	%u191 = call %struct.node* @inOrder(%struct.tnode* %u190)
	%u192 = call %struct.node* @concatLists(%struct.node* %u181, %struct.node* %u191)
	%u193 = call %struct.node* @concatLists(%struct.node* %u188, %struct.node* %u192)
	ret %struct.node* %u193
LU85:
	ret %struct.node* null
}

define i64 @bintreesearch(%struct.tnode* %root, i64 %target)
{
LU88:
	%u198 = sub i64 0, 1
	call void @printlnInt(i64 %u198)
	%u199 = icmp ne %struct.tnode* %root, null
	br i1 %u199, label %LU89, label %LU96
LU89:
	%u200 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 0
	%u201 = load i64, i64* %u200
	%u202 = icmp eq i64 %u201, %target
	br i1 %u202, label %LU90, label %LU91
LU90:
	ret i64 1
LU91:
	br label %LU92
LU92:
	%u203 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 0
	%u204 = load i64, i64* %u203
	%u205 = icmp slt i64 %target, %u204
	br i1 %u205, label %LU93, label %LU94
LU93:
	%u206 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 1
	%u207 = load %struct.tnode*, %struct.tnode** %u206
	%u208 = call i64 @bintreesearch(%struct.tnode* %u207, i64 %target)
	ret i64 %u208
LU94:
	%u209 = getelementptr %struct.tnode, %struct.tnode* %root, i32 0, i32 2
	%u210 = load %struct.tnode*, %struct.tnode** %u209
	%u211 = call i64 @bintreesearch(%struct.tnode* %u210, i64 %target)
	ret i64 %u211
LU96:
	br label %LU97
LU97:
	ret i64 0
}

define %struct.tnode* @buildTree(%struct.node* %list)
{
LU99:
	br label %LU100
LU100:
	%u214 = phi i64 [0, %LU99], [%u221, %LU101]
	%u218 = phi %struct.tnode* [null, %LU99], [%u220, %LU101]
	%u216 = call i64 @size(%struct.node* %list)
	%u217 = icmp slt i64 %u214, %u216
	br i1 %u217, label %LU101, label %LU102
LU101:
	%u219 = call i64 @get(%struct.node* %list, i64 %u214)
	%u220 = call %struct.tnode* @treeadd(%struct.tnode* %u218, i64 %u219)
	%u221 = add i64 %u214, 1
	br label %LU100
LU102:
	ret %struct.tnode* %u218
}

define void @treeMain(%struct.node* %list)
{
LU104:
	%u224 = call %struct.tnode* @buildTree(%struct.node* %list)
	call void @treeprint(%struct.tnode* %u224)
	%u225 = sub i64 0, 999
	call void @printlnInt(i64 %u225)
	%u226 = call %struct.node* @inOrder(%struct.tnode* %u224)
	call void @printList(%struct.node* %u226)
	%u227 = sub i64 0, 999
	call void @printlnInt(i64 %u227)
	call void @freeList(%struct.node* %u226)
	%u228 = call %struct.node* @postOrder(%struct.tnode* %u224)
	call void @printList(%struct.node* %u228)
	%u229 = sub i64 0, 999
	call void @printlnInt(i64 %u229)
	call void @freeList(%struct.node* %u228)
	%u230 = call i64 @treesearch(%struct.tnode* %u224, i64 0)
	call void @printlnInt(i64 %u230)
	%u231 = sub i64 0, 999
	call void @printlnInt(i64 %u231)
	%u232 = call i64 @treesearch(%struct.tnode* %u224, i64 10)
	call void @printlnInt(i64 %u232)
	%u233 = sub i64 0, 999
	call void @printlnInt(i64 %u233)
	%u234 = sub i64 0, 2
	%u235 = call i64 @treesearch(%struct.tnode* %u224, i64 %u234)
	call void @printlnInt(i64 %u235)
	%u236 = sub i64 0, 999
	call void @printlnInt(i64 %u236)
	%u237 = call i64 @treesearch(%struct.tnode* %u224, i64 2)
	call void @printlnInt(i64 %u237)
	%u238 = sub i64 0, 999
	call void @printlnInt(i64 %u238)
	%u239 = call i64 @treesearch(%struct.tnode* %u224, i64 3)
	call void @printlnInt(i64 %u239)
	%u240 = sub i64 0, 999
	call void @printlnInt(i64 %u240)
	%u241 = call i64 @treesearch(%struct.tnode* %u224, i64 9)
	call void @printlnInt(i64 %u241)
	%u242 = sub i64 0, 999
	call void @printlnInt(i64 %u242)
	%u243 = call i64 @treesearch(%struct.tnode* %u224, i64 1)
	call void @printlnInt(i64 %u243)
	%u244 = sub i64 0, 999
	call void @printlnInt(i64 %u244)
	%u245 = call i64 @bintreesearch(%struct.tnode* %u224, i64 0)
	call void @printlnInt(i64 %u245)
	%u246 = sub i64 0, 999
	call void @printlnInt(i64 %u246)
	%u247 = call i64 @bintreesearch(%struct.tnode* %u224, i64 10)
	call void @printlnInt(i64 %u247)
	%u248 = sub i64 0, 999
	call void @printlnInt(i64 %u248)
	%u249 = sub i64 0, 2
	%u250 = call i64 @bintreesearch(%struct.tnode* %u224, i64 %u249)
	call void @printlnInt(i64 %u250)
	%u251 = sub i64 0, 999
	call void @printlnInt(i64 %u251)
	%u252 = call i64 @bintreesearch(%struct.tnode* %u224, i64 2)
	call void @printlnInt(i64 %u252)
	%u253 = sub i64 0, 999
	call void @printlnInt(i64 %u253)
	%u254 = call i64 @bintreesearch(%struct.tnode* %u224, i64 3)
	call void @printlnInt(i64 %u254)
	%u255 = sub i64 0, 999
	call void @printlnInt(i64 %u255)
	%u256 = call i64 @bintreesearch(%struct.tnode* %u224, i64 9)
	call void @printlnInt(i64 %u256)
	%u257 = sub i64 0, 999
	call void @printlnInt(i64 %u257)
	%u258 = call i64 @bintreesearch(%struct.tnode* %u224, i64 1)
	call void @printlnInt(i64 %u258)
	%u259 = sub i64 0, 999
	call void @printlnInt(i64 %u259)
	call void @freeTree(%struct.tnode* %u224)
	ret void
}

define %struct.node* @myCopy(%struct.node* %src)
{
LU106:
	%u262 = icmp eq %struct.node* %src, null
	br i1 %u262, label %LU107, label %LU108
LU107:
	ret %struct.node* null
LU108:
	br label %LU109
LU109:
	%u263 = getelementptr %struct.node, %struct.node* %src, i32 0, i32 0
	%u264 = load i64, i64* %u263
	%u265 = call %struct.node* @add(%struct.node* null, i64 %u264)
	%u266 = getelementptr %struct.node, %struct.node* %src, i32 0, i32 1
	%u267 = load %struct.node*, %struct.node** %u266
	%u268 = call %struct.node* @myCopy(%struct.node* %u267)
	%u269 = call %struct.node* @concatLists(%struct.node* %u265, %struct.node* %u268)
	ret %struct.node* %u269
}

define i64 @main()
{
LU111:
	br label %LU112
LU112:
	%u270 = phi i64 [0, %LU111], [%u278, %LU113]
	%u273 = phi %struct.node* [null, %LU111], [%u274, %LU113]
	%u279 = phi %struct.node* [null, %LU111], [%u275, %LU113]
	%u280 = phi %struct.node* [null, %LU111], [%u276, %LU113]
	%u271 = icmp slt i64 %u270, 10
	br i1 %u271, label %LU113, label %LU114
LU113:
	%u272 = call i64 @readInt()
	%u274 = call %struct.node* @add(%struct.node* %u273, i64 %u272)
	%u275 = call %struct.node* @myCopy(%struct.node* %u274)
	%u276 = call %struct.node* @myCopy(%struct.node* %u274)
	%u277 = call %struct.node* @quickSortMain(%struct.node* %u275)
	call void @freeList(%struct.node* %u277)
	call void @treeMain(%struct.node* %u276)
	%u278 = add i64 %u270, 1
	br label %LU112
LU114:
	call void @freeList(%struct.node* %u273)
	call void @freeList(%struct.node* %u279)
	call void @freeList(%struct.node* %u280)
	ret i64 0
}

declare i8* @malloc(i64)
declare void @free(i8*)
declare void @printInt(i64)
declare void @printlnInt(i64)
declare i64 @readInt()
