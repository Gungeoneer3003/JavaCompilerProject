	.arch armv8-a
	.comm	a,8,8
	.comm	b,8,8
	.comm	i,8,8

	.text
	.align 2
	.global concatLists
	.type concatLists, %function
concatLists:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #96
	stur x0, [x29, #-8]
	stur x1, [x29, #-16]
.LU1:
	ldur x9, [x29, #-8]
	mov x10, #0
	cmp x9, x10
	cset x9, eq
	stur x9, [x29, #-24]
	ldur x9, [x29, #-24]
	cmp x9, #0
	b.ne .LU2
	b .LU3
.LU2:
	ldur x0, [x29, #-16]
	b .concatLists_return
.LU3:
	b .LU4
.LU4:
	ldur x9, [x29, #-8]
	stur x9, [x29, #-32]
	b .LU5
.LU5:
	ldur x9, [x29, #-32]
	stur x9, [x29, #-40]
	ldur x9, [x29, #-40]
	add x9, x9, #8
	stur x9, [x29, #-48]
	ldur x9, [x29, #-48]
	ldr x10, [x9]
	stur x10, [x29, #-56]
	ldur x9, [x29, #-56]
	mov x10, #0
	cmp x9, x10
	cset x9, ne
	stur x9, [x29, #-64]
	ldur x9, [x29, #-64]
	cmp x9, #0
	b.ne .LU6
	b .LU7
.LU6:
	ldur x9, [x29, #-40]
	add x9, x9, #8
	stur x9, [x29, #-72]
	ldur x9, [x29, #-72]
	ldr x10, [x9]
	stur x10, [x29, #-80]
	ldur x9, [x29, #-80]
	stur x9, [x29, #-32]
	b .LU5
.LU7:
	ldur x9, [x29, #-40]
	add x9, x9, #8
	stur x9, [x29, #-88]
	ldur x10, [x29, #-16]
	ldur x9, [x29, #-88]
	str x10, [x9]
	ldur x0, [x29, #-8]
	b .concatLists_return
.concatLists_return:
	add sp, sp, #96
	ldp x29, x30, [sp], #16
	ret
	.size concatLists, .-concatLists

	.align 2
	.global add
	.type add, %function
add:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #48
	stur x0, [x29, #-8]
	stur x1, [x29, #-16]
.LU9:
	mov x0, #16
	bl malloc
	stur x0, [x29, #-24]
	ldur x9, [x29, #-24]
	stur x9, [x29, #-32]
	ldur x9, [x29, #-32]
	stur x9, [x29, #-40]
	ldur x10, [x29, #-16]
	ldur x9, [x29, #-40]
	str x10, [x9]
	ldur x9, [x29, #-32]
	add x9, x9, #8
	stur x9, [x29, #-48]
	ldur x10, [x29, #-8]
	ldur x9, [x29, #-48]
	str x10, [x9]
	ldur x0, [x29, #-32]
	b .add_return
.add_return:
	add sp, sp, #48
	ldp x29, x30, [sp], #16
	ret
	.size add, .-add

	.align 2
	.global size
	.type size, %function
size:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #48
	stur x0, [x29, #-8]
.LU11:
	ldur x9, [x29, #-8]
	mov x10, #0
	cmp x9, x10
	cset x9, eq
	stur x9, [x29, #-16]
	ldur x9, [x29, #-16]
	cmp x9, #0
	b.ne .LU12
	b .LU13
.LU12:
	mov x0, #0
	b .size_return
.LU13:
	b .LU14
.LU14:
	ldur x9, [x29, #-8]
	add x9, x9, #8
	stur x9, [x29, #-24]
	ldur x9, [x29, #-24]
	ldr x10, [x9]
	stur x10, [x29, #-32]
	ldur x0, [x29, #-32]
	bl size
	stur x0, [x29, #-40]
	mov x9, #1
	ldur x10, [x29, #-40]
	add x9, x9, x10
	stur x9, [x29, #-48]
	ldur x0, [x29, #-48]
	b .size_return
.size_return:
	add sp, sp, #48
	ldp x29, x30, [sp], #16
	ret
	.size size, .-size

	.align 2
	.global get
	.type get, %function
get:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #80
	stur x0, [x29, #-8]
	stur x1, [x29, #-16]
.LU16:
	ldur x9, [x29, #-16]
	mov x10, #0
	cmp x9, x10
	cset x9, eq
	stur x9, [x29, #-24]
	ldur x9, [x29, #-24]
	cmp x9, #0
	b.ne .LU17
	b .LU18
.LU17:
	ldur x9, [x29, #-8]
	stur x9, [x29, #-32]
	ldur x9, [x29, #-32]
	ldr x10, [x9]
	stur x10, [x29, #-40]
	ldur x0, [x29, #-40]
	b .get_return
.LU18:
	b .LU19
.LU19:
	ldur x9, [x29, #-8]
	add x9, x9, #8
	stur x9, [x29, #-48]
	ldur x9, [x29, #-48]
	ldr x10, [x9]
	stur x10, [x29, #-56]
	ldur x9, [x29, #-16]
	mov x10, #1
	sub x9, x9, x10
	stur x9, [x29, #-64]
	ldur x0, [x29, #-56]
	ldur x1, [x29, #-64]
	bl get
	stur x0, [x29, #-72]
	ldur x0, [x29, #-72]
	b .get_return
.get_return:
	add sp, sp, #80
	ldp x29, x30, [sp], #16
	ret
	.size get, .-get

	.align 2
	.global pop
	.type pop, %function
pop:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #32
	stur x0, [x29, #-8]
.LU21:
	ldur x9, [x29, #-8]
	add x9, x9, #8
	stur x9, [x29, #-16]
	ldur x9, [x29, #-16]
	ldr x10, [x9]
	stur x10, [x29, #-24]
	ldur x0, [x29, #-24]
	b .pop_return
.pop_return:
	add sp, sp, #32
	ldp x29, x30, [sp], #16
	ret
	.size pop, .-pop

	.align 2
	.global printList
	.type printList, %function
printList:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #48
	stur x0, [x29, #-8]
.LU23:
	ldur x9, [x29, #-8]
	mov x10, #0
	cmp x9, x10
	cset x9, ne
	stur x9, [x29, #-16]
	ldur x9, [x29, #-16]
	cmp x9, #0
	b.ne .LU24
	b .LU25
.LU24:
	ldur x9, [x29, #-8]
	stur x9, [x29, #-24]
	ldur x9, [x29, #-24]
	ldr x10, [x9]
	stur x10, [x29, #-32]
	ldur x0, [x29, #-32]
	bl printlnInt
	ldur x9, [x29, #-8]
	add x9, x9, #8
	stur x9, [x29, #-40]
	ldur x9, [x29, #-40]
	ldr x10, [x9]
	stur x10, [x29, #-48]
	ldur x0, [x29, #-48]
	bl printList
	b .LU26
.LU26:
	b .printList_return
.LU25:
	b .LU26
.printList_return:
	add sp, sp, #48
	ldp x29, x30, [sp], #16
	ret
	.size printList, .-printList

	.align 2
	.global treeprint
	.type treeprint, %function
treeprint:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #64
	stur x0, [x29, #-8]
.LU28:
	ldur x9, [x29, #-8]
	mov x10, #0
	cmp x9, x10
	cset x9, ne
	stur x9, [x29, #-16]
	ldur x9, [x29, #-16]
	cmp x9, #0
	b.ne .LU29
	b .LU30
.LU29:
	ldur x9, [x29, #-8]
	add x9, x9, #8
	stur x9, [x29, #-24]
	ldur x9, [x29, #-24]
	ldr x10, [x9]
	stur x10, [x29, #-32]
	ldur x0, [x29, #-32]
	bl treeprint
	ldur x9, [x29, #-8]
	stur x9, [x29, #-40]
	ldur x9, [x29, #-40]
	ldr x10, [x9]
	stur x10, [x29, #-48]
	ldur x0, [x29, #-48]
	bl printlnInt
	ldur x9, [x29, #-8]
	add x9, x9, #16
	stur x9, [x29, #-56]
	ldur x9, [x29, #-56]
	ldr x10, [x9]
	stur x10, [x29, #-64]
	ldur x0, [x29, #-64]
	bl treeprint
	b .LU31
.LU31:
	b .treeprint_return
.LU30:
	b .LU31
.treeprint_return:
	add sp, sp, #64
	ldp x29, x30, [sp], #16
	ret
	.size treeprint, .-treeprint

	.align 2
	.global freeList
	.type freeList, %function
freeList:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #48
	stur x0, [x29, #-8]
.LU33:
	ldur x9, [x29, #-8]
	mov x10, #0
	cmp x9, x10
	cset x9, ne
	stur x9, [x29, #-16]
	ldur x9, [x29, #-16]
	cmp x9, #0
	b.ne .LU34
	b .LU35
.LU34:
	ldur x9, [x29, #-8]
	add x9, x9, #8
	stur x9, [x29, #-24]
	ldur x9, [x29, #-24]
	ldr x10, [x9]
	stur x10, [x29, #-32]
	ldur x0, [x29, #-32]
	bl freeList
	ldur x9, [x29, #-8]
	stur x9, [x29, #-40]
	ldur x0, [x29, #-40]
	bl free
	b .LU36
.LU36:
	b .freeList_return
.LU35:
	b .LU36
.freeList_return:
	add sp, sp, #48
	ldp x29, x30, [sp], #16
	ret
	.size freeList, .-freeList

	.align 2
	.global freeTree
	.type freeTree, %function
freeTree:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #64
	stur x0, [x29, #-8]
.LU38:
	ldur x9, [x29, #-8]
	mov x10, #0
	cmp x9, x10
	cset x9, eq
	stur x9, [x29, #-16]
	mov x9, #1
	ldur x10, [x29, #-16]
	eor x9, x9, x10
	stur x9, [x29, #-24]
	ldur x9, [x29, #-24]
	cmp x9, #0
	b.ne .LU39
	b .LU40
.LU39:
	ldur x9, [x29, #-8]
	add x9, x9, #8
	stur x9, [x29, #-32]
	ldur x9, [x29, #-32]
	ldr x10, [x9]
	stur x10, [x29, #-40]
	ldur x0, [x29, #-40]
	bl freeTree
	ldur x9, [x29, #-8]
	add x9, x9, #16
	stur x9, [x29, #-48]
	ldur x9, [x29, #-48]
	ldr x10, [x9]
	stur x10, [x29, #-56]
	ldur x0, [x29, #-56]
	bl freeTree
	ldur x9, [x29, #-8]
	stur x9, [x29, #-64]
	ldur x0, [x29, #-64]
	bl free
	b .LU41
.LU41:
	b .freeTree_return
.LU40:
	b .LU41
.freeTree_return:
	add sp, sp, #64
	ldp x29, x30, [sp], #16
	ret
	.size freeTree, .-freeTree

	.align 2
	.global postOrder
	.type postOrder, %function
postOrder:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #128
	stur x0, [x29, #-8]
.LU43:
	ldur x9, [x29, #-8]
	mov x10, #0
	cmp x9, x10
	cset x9, ne
	stur x9, [x29, #-16]
	ldur x9, [x29, #-16]
	cmp x9, #0
	b.ne .LU44
	b .LU45
.LU44:
	mov x0, #16
	bl malloc
	stur x0, [x29, #-24]
	ldur x9, [x29, #-24]
	stur x9, [x29, #-32]
	ldur x9, [x29, #-8]
	stur x9, [x29, #-40]
	ldur x9, [x29, #-40]
	ldr x10, [x9]
	stur x10, [x29, #-48]
	ldur x9, [x29, #-32]
	stur x9, [x29, #-56]
	ldur x10, [x29, #-48]
	ldur x9, [x29, #-56]
	str x10, [x9]
	ldur x9, [x29, #-32]
	add x9, x9, #8
	stur x9, [x29, #-64]
	mov x10, #0
	ldur x9, [x29, #-64]
	str x10, [x9]
	ldur x9, [x29, #-8]
	add x9, x9, #8
	stur x9, [x29, #-72]
	ldur x9, [x29, #-72]
	ldr x10, [x9]
	stur x10, [x29, #-80]
	ldur x0, [x29, #-80]
	bl postOrder
	stur x0, [x29, #-88]
	ldur x9, [x29, #-8]
	add x9, x9, #16
	stur x9, [x29, #-96]
	ldur x9, [x29, #-96]
	ldr x10, [x9]
	stur x10, [x29, #-104]
	ldur x0, [x29, #-104]
	bl postOrder
	stur x0, [x29, #-112]
	ldur x0, [x29, #-88]
	ldur x1, [x29, #-112]
	bl concatLists
	stur x0, [x29, #-120]
	ldur x0, [x29, #-120]
	ldur x1, [x29, #-32]
	bl concatLists
	stur x0, [x29, #-128]
	ldur x0, [x29, #-128]
	b .postOrder_return
.LU45:
	b .LU46
.LU46:
	mov x0, #0
	b .postOrder_return
.postOrder_return:
	add sp, sp, #128
	ldp x29, x30, [sp], #16
	ret
	.size postOrder, .-postOrder

	.align 2
	.global treeadd
	.type treeadd, %function
treeadd:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #160
	stur x0, [x29, #-8]
	stur x1, [x29, #-16]
.LU48:
	ldur x9, [x29, #-8]
	mov x10, #0
	cmp x9, x10
	cset x9, eq
	stur x9, [x29, #-24]
	ldur x9, [x29, #-24]
	cmp x9, #0
	b.ne .LU49
	b .LU50
.LU49:
	mov x0, #24
	bl malloc
	stur x0, [x29, #-32]
	ldur x9, [x29, #-32]
	stur x9, [x29, #-40]
	ldur x9, [x29, #-40]
	stur x9, [x29, #-48]
	ldur x10, [x29, #-16]
	ldur x9, [x29, #-48]
	str x10, [x9]
	ldur x9, [x29, #-40]
	add x9, x9, #8
	stur x9, [x29, #-56]
	mov x10, #0
	ldur x9, [x29, #-56]
	str x10, [x9]
	ldur x9, [x29, #-40]
	add x9, x9, #16
	stur x9, [x29, #-64]
	mov x10, #0
	ldur x9, [x29, #-64]
	str x10, [x9]
	ldur x0, [x29, #-40]
	b .treeadd_return
.LU50:
	b .LU51
.LU51:
	ldur x9, [x29, #-8]
	stur x9, [x29, #-72]
	ldur x9, [x29, #-72]
	ldr x10, [x9]
	stur x10, [x29, #-80]
	ldur x9, [x29, #-16]
	ldur x10, [x29, #-80]
	cmp x9, x10
	cset x9, lt
	stur x9, [x29, #-88]
	ldur x9, [x29, #-88]
	cmp x9, #0
	b.ne .LU52
	b .LU53
.LU52:
	ldur x9, [x29, #-8]
	add x9, x9, #8
	stur x9, [x29, #-96]
	ldur x9, [x29, #-96]
	ldr x10, [x9]
	stur x10, [x29, #-104]
	ldur x0, [x29, #-104]
	ldur x1, [x29, #-16]
	bl treeadd
	stur x0, [x29, #-112]
	ldur x9, [x29, #-8]
	add x9, x9, #8
	stur x9, [x29, #-120]
	ldur x10, [x29, #-112]
	ldur x9, [x29, #-120]
	str x10, [x9]
	b .LU54
.LU54:
	ldur x0, [x29, #-8]
	b .treeadd_return
.LU53:
	ldur x9, [x29, #-8]
	add x9, x9, #16
	stur x9, [x29, #-128]
	ldur x9, [x29, #-128]
	ldr x10, [x9]
	stur x10, [x29, #-136]
	ldur x0, [x29, #-136]
	ldur x1, [x29, #-16]
	bl treeadd
	stur x0, [x29, #-144]
	ldur x9, [x29, #-8]
	add x9, x9, #16
	stur x9, [x29, #-152]
	ldur x10, [x29, #-144]
	ldur x9, [x29, #-152]
	str x10, [x9]
	b .LU54
.treeadd_return:
	add sp, sp, #160
	ldp x29, x30, [sp], #16
	ret
	.size treeadd, .-treeadd

	.align 2
	.global quickSort
	.type quickSort, %function
quickSort:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #272
	stur x0, [x29, #-8]
.LU56:
	ldur x0, [x29, #-8]
	bl size
	stur x0, [x29, #-16]
	ldur x9, [x29, #-16]
	mov x10, #1
	cmp x9, x10
	cset x9, le
	stur x9, [x29, #-24]
	ldur x9, [x29, #-24]
	cmp x9, #0
	b.ne .LU57
	b .LU58
.LU57:
	ldur x0, [x29, #-8]
	b .quickSort_return
.LU58:
	b .LU59
.LU59:
	ldur x0, [x29, #-8]
	mov x1, #0
	bl get
	stur x0, [x29, #-32]
	ldur x0, [x29, #-8]
	bl size
	stur x0, [x29, #-40]
	ldur x9, [x29, #-40]
	mov x10, #1
	sub x9, x9, x10
	stur x9, [x29, #-48]
	ldur x0, [x29, #-8]
	ldur x1, [x29, #-48]
	bl get
	stur x0, [x29, #-56]
	ldur x9, [x29, #-32]
	ldur x10, [x29, #-56]
	add x9, x9, x10
	stur x9, [x29, #-64]
	ldur x9, [x29, #-64]
	mov x10, #2
	sdiv x9, x9, x10
	stur x9, [x29, #-72]
	ldur x9, [x29, #-8]
	stur x9, [x29, #-80]
	mov x9, #0
	stur x9, [x29, #-88]
	mov x9, #0
	stur x9, [x29, #-96]
	mov x9, #0
	stur x9, [x29, #-104]
	b .LU60
.LU60:
	ldur x9, [x29, #-80]
	stur x9, [x29, #-112]
	ldur x9, [x29, #-88]
	stur x9, [x29, #-120]
	ldur x9, [x29, #-96]
	stur x9, [x29, #-128]
	ldur x9, [x29, #-104]
	stur x9, [x29, #-136]
	ldur x9, [x29, #-112]
	mov x10, #0
	cmp x9, x10
	cset x9, ne
	stur x9, [x29, #-144]
	ldur x9, [x29, #-144]
	cmp x9, #0
	b.ne .LU61
	b .LU62
.LU61:
	ldur x0, [x29, #-8]
	ldur x1, [x29, #-120]
	bl get
	stur x0, [x29, #-152]
	ldur x9, [x29, #-152]
	ldur x10, [x29, #-72]
	cmp x9, x10
	cset x9, gt
	stur x9, [x29, #-160]
	ldur x9, [x29, #-160]
	cmp x9, #0
	b.ne .LU63
	b .LU64
.LU63:
	ldur x0, [x29, #-8]
	ldur x1, [x29, #-120]
	bl get
	stur x0, [x29, #-168]
	ldur x0, [x29, #-128]
	ldur x1, [x29, #-168]
	bl add
	stur x0, [x29, #-176]
	ldur x9, [x29, #-136]
	stur x9, [x29, #-184]
	ldur x9, [x29, #-176]
	stur x9, [x29, #-192]
	b .LU65
.LU65:
	ldur x9, [x29, #-184]
	stur x9, [x29, #-200]
	ldur x9, [x29, #-192]
	stur x9, [x29, #-208]
	ldur x9, [x29, #-112]
	add x9, x9, #8
	stur x9, [x29, #-216]
	ldur x9, [x29, #-216]
	ldr x10, [x9]
	stur x10, [x29, #-224]
	ldur x9, [x29, #-120]
	mov x10, #1
	add x9, x9, x10
	stur x9, [x29, #-232]
	ldur x9, [x29, #-224]
	stur x9, [x29, #-80]
	ldur x9, [x29, #-232]
	stur x9, [x29, #-88]
	ldur x9, [x29, #-208]
	stur x9, [x29, #-96]
	ldur x9, [x29, #-200]
	stur x9, [x29, #-104]
	b .LU60
.LU64:
	ldur x0, [x29, #-8]
	ldur x1, [x29, #-120]
	bl get
	stur x0, [x29, #-240]
	ldur x0, [x29, #-136]
	ldur x1, [x29, #-240]
	bl add
	stur x0, [x29, #-248]
	ldur x9, [x29, #-248]
	stur x9, [x29, #-184]
	ldur x9, [x29, #-128]
	stur x9, [x29, #-192]
	b .LU65
.LU62:
	ldur x0, [x29, #-8]
	bl freeList
	ldur x0, [x29, #-136]
	bl quickSort
	stur x0, [x29, #-256]
	ldur x0, [x29, #-128]
	bl quickSort
	stur x0, [x29, #-264]
	ldur x0, [x29, #-256]
	ldur x1, [x29, #-264]
	bl concatLists
	stur x0, [x29, #-272]
	ldur x0, [x29, #-272]
	b .quickSort_return
.quickSort_return:
	add sp, sp, #272
	ldp x29, x30, [sp], #16
	ret
	.size quickSort, .-quickSort

	.align 2
	.global quickSortMain
	.type quickSortMain, %function
quickSortMain:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #32
	stur x0, [x29, #-8]
.LU67:
	ldur x0, [x29, #-8]
	bl printList
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-16]
	ldur x0, [x29, #-16]
	bl printlnInt
	ldur x0, [x29, #-8]
	bl printList
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-24]
	ldur x0, [x29, #-24]
	bl printlnInt
	ldur x0, [x29, #-8]
	bl printList
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-32]
	ldur x0, [x29, #-32]
	bl printlnInt
	mov x0, #0
	b .quickSortMain_return
.quickSortMain_return:
	add sp, sp, #32
	ldp x29, x30, [sp], #16
	ret
	.size quickSortMain, .-quickSortMain

	.align 2
	.global treesearch
	.type treesearch, %function
treesearch:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #128
	stur x0, [x29, #-8]
	stur x1, [x29, #-16]
.LU69:
	mov x9, #0
	mov x10, #1
	sub x9, x9, x10
	stur x9, [x29, #-24]
	ldur x0, [x29, #-24]
	bl printlnInt
	ldur x9, [x29, #-8]
	mov x10, #0
	cmp x9, x10
	cset x9, ne
	stur x9, [x29, #-32]
	ldur x9, [x29, #-32]
	cmp x9, #0
	b.ne .LU70
	b .LU80
.LU70:
	ldur x9, [x29, #-8]
	stur x9, [x29, #-40]
	ldur x9, [x29, #-40]
	ldr x10, [x9]
	stur x10, [x29, #-48]
	ldur x9, [x29, #-48]
	ldur x10, [x29, #-16]
	cmp x9, x10
	cset x9, eq
	stur x9, [x29, #-56]
	ldur x9, [x29, #-56]
	cmp x9, #0
	b.ne .LU71
	b .LU72
.LU71:
	mov x0, #1
	b .treesearch_return
.LU72:
	b .LU73
.LU73:
	ldur x9, [x29, #-8]
	add x9, x9, #8
	stur x9, [x29, #-64]
	ldur x9, [x29, #-64]
	ldr x10, [x9]
	stur x10, [x29, #-72]
	ldur x0, [x29, #-72]
	ldur x1, [x29, #-16]
	bl treesearch
	stur x0, [x29, #-80]
	ldur x9, [x29, #-80]
	mov x10, #1
	cmp x9, x10
	cset x9, eq
	stur x9, [x29, #-88]
	ldur x9, [x29, #-88]
	cmp x9, #0
	b.ne .LU74
	b .LU75
.LU74:
	mov x0, #1
	b .treesearch_return
.LU75:
	b .LU76
.LU76:
	ldur x9, [x29, #-8]
	add x9, x9, #16
	stur x9, [x29, #-96]
	ldur x9, [x29, #-96]
	ldr x10, [x9]
	stur x10, [x29, #-104]
	ldur x0, [x29, #-104]
	ldur x1, [x29, #-16]
	bl treesearch
	stur x0, [x29, #-112]
	ldur x9, [x29, #-112]
	mov x10, #1
	cmp x9, x10
	cset x9, eq
	stur x9, [x29, #-120]
	ldur x9, [x29, #-120]
	cmp x9, #0
	b.ne .LU77
	b .LU78
.LU77:
	mov x0, #1
	b .treesearch_return
.LU78:
	mov x0, #0
	b .treesearch_return
.LU80:
	b .LU81
.LU81:
	mov x0, #0
	b .treesearch_return
.treesearch_return:
	add sp, sp, #128
	ldp x29, x30, [sp], #16
	ret
	.size treesearch, .-treesearch

	.align 2
	.global inOrder
	.type inOrder, %function
inOrder:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #128
	stur x0, [x29, #-8]
.LU83:
	ldur x9, [x29, #-8]
	mov x10, #0
	cmp x9, x10
	cset x9, ne
	stur x9, [x29, #-16]
	ldur x9, [x29, #-16]
	cmp x9, #0
	b.ne .LU84
	b .LU85
.LU84:
	mov x0, #16
	bl malloc
	stur x0, [x29, #-24]
	ldur x9, [x29, #-24]
	stur x9, [x29, #-32]
	ldur x9, [x29, #-8]
	stur x9, [x29, #-40]
	ldur x9, [x29, #-40]
	ldr x10, [x9]
	stur x10, [x29, #-48]
	ldur x9, [x29, #-32]
	stur x9, [x29, #-56]
	ldur x10, [x29, #-48]
	ldur x9, [x29, #-56]
	str x10, [x9]
	ldur x9, [x29, #-32]
	add x9, x9, #8
	stur x9, [x29, #-64]
	mov x10, #0
	ldur x9, [x29, #-64]
	str x10, [x9]
	ldur x9, [x29, #-8]
	add x9, x9, #8
	stur x9, [x29, #-72]
	ldur x9, [x29, #-72]
	ldr x10, [x9]
	stur x10, [x29, #-80]
	ldur x0, [x29, #-80]
	bl inOrder
	stur x0, [x29, #-88]
	ldur x9, [x29, #-8]
	add x9, x9, #16
	stur x9, [x29, #-96]
	ldur x9, [x29, #-96]
	ldr x10, [x9]
	stur x10, [x29, #-104]
	ldur x0, [x29, #-104]
	bl inOrder
	stur x0, [x29, #-112]
	ldur x0, [x29, #-32]
	ldur x1, [x29, #-112]
	bl concatLists
	stur x0, [x29, #-120]
	ldur x0, [x29, #-88]
	ldur x1, [x29, #-120]
	bl concatLists
	stur x0, [x29, #-128]
	ldur x0, [x29, #-128]
	b .inOrder_return
.LU85:
	mov x0, #0
	b .inOrder_return
.inOrder_return:
	add sp, sp, #128
	ldp x29, x30, [sp], #16
	ret
	.size inOrder, .-inOrder

	.align 2
	.global bintreesearch
	.type bintreesearch, %function
bintreesearch:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #128
	stur x0, [x29, #-8]
	stur x1, [x29, #-16]
.LU88:
	mov x9, #0
	mov x10, #1
	sub x9, x9, x10
	stur x9, [x29, #-24]
	ldur x0, [x29, #-24]
	bl printlnInt
	ldur x9, [x29, #-8]
	mov x10, #0
	cmp x9, x10
	cset x9, ne
	stur x9, [x29, #-32]
	ldur x9, [x29, #-32]
	cmp x9, #0
	b.ne .LU89
	b .LU96
.LU89:
	ldur x9, [x29, #-8]
	stur x9, [x29, #-40]
	ldur x9, [x29, #-40]
	ldr x10, [x9]
	stur x10, [x29, #-48]
	ldur x9, [x29, #-48]
	ldur x10, [x29, #-16]
	cmp x9, x10
	cset x9, eq
	stur x9, [x29, #-56]
	ldur x9, [x29, #-56]
	cmp x9, #0
	b.ne .LU90
	b .LU91
.LU90:
	mov x0, #1
	b .bintreesearch_return
.LU91:
	b .LU92
.LU92:
	ldur x9, [x29, #-8]
	stur x9, [x29, #-64]
	ldur x9, [x29, #-64]
	ldr x10, [x9]
	stur x10, [x29, #-72]
	ldur x9, [x29, #-16]
	ldur x10, [x29, #-72]
	cmp x9, x10
	cset x9, lt
	stur x9, [x29, #-80]
	ldur x9, [x29, #-80]
	cmp x9, #0
	b.ne .LU93
	b .LU94
.LU93:
	ldur x9, [x29, #-8]
	add x9, x9, #8
	stur x9, [x29, #-88]
	ldur x9, [x29, #-88]
	ldr x10, [x9]
	stur x10, [x29, #-96]
	ldur x0, [x29, #-96]
	ldur x1, [x29, #-16]
	bl bintreesearch
	stur x0, [x29, #-104]
	ldur x0, [x29, #-104]
	b .bintreesearch_return
.LU94:
	ldur x9, [x29, #-8]
	add x9, x9, #16
	stur x9, [x29, #-112]
	ldur x9, [x29, #-112]
	ldr x10, [x9]
	stur x10, [x29, #-120]
	ldur x0, [x29, #-120]
	ldur x1, [x29, #-16]
	bl bintreesearch
	stur x0, [x29, #-128]
	ldur x0, [x29, #-128]
	b .bintreesearch_return
.LU96:
	b .LU97
.LU97:
	mov x0, #0
	b .bintreesearch_return
.bintreesearch_return:
	add sp, sp, #128
	ldp x29, x30, [sp], #16
	ret
	.size bintreesearch, .-bintreesearch

	.align 2
	.global buildTree
	.type buildTree, %function
buildTree:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #80
	stur x0, [x29, #-8]
.LU99:
	mov x9, #0
	stur x9, [x29, #-16]
	mov x9, #0
	stur x9, [x29, #-24]
	b .LU100
.LU100:
	ldur x9, [x29, #-16]
	stur x9, [x29, #-32]
	ldur x9, [x29, #-24]
	stur x9, [x29, #-40]
	ldur x0, [x29, #-8]
	bl size
	stur x0, [x29, #-48]
	ldur x9, [x29, #-32]
	ldur x10, [x29, #-48]
	cmp x9, x10
	cset x9, lt
	stur x9, [x29, #-56]
	ldur x9, [x29, #-56]
	cmp x9, #0
	b.ne .LU101
	b .LU102
.LU101:
	ldur x0, [x29, #-8]
	ldur x1, [x29, #-32]
	bl get
	stur x0, [x29, #-64]
	ldur x0, [x29, #-40]
	ldur x1, [x29, #-64]
	bl treeadd
	stur x0, [x29, #-72]
	ldur x9, [x29, #-32]
	mov x10, #1
	add x9, x9, x10
	stur x9, [x29, #-80]
	ldur x9, [x29, #-80]
	stur x9, [x29, #-16]
	ldur x9, [x29, #-72]
	stur x9, [x29, #-24]
	b .LU100
.LU102:
	ldur x0, [x29, #-40]
	b .buildTree_return
.buildTree_return:
	add sp, sp, #80
	ldp x29, x30, [sp], #16
	ret
	.size buildTree, .-buildTree

	.align 2
	.global treeMain
	.type treeMain, %function
treeMain:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #304
	stur x0, [x29, #-8]
.LU104:
	ldur x0, [x29, #-8]
	bl buildTree
	stur x0, [x29, #-16]
	ldur x0, [x29, #-16]
	bl treeprint
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-24]
	ldur x0, [x29, #-24]
	bl printlnInt
	ldur x0, [x29, #-16]
	bl inOrder
	stur x0, [x29, #-32]
	ldur x0, [x29, #-32]
	bl printList
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-40]
	ldur x0, [x29, #-40]
	bl printlnInt
	ldur x0, [x29, #-32]
	bl freeList
	ldur x0, [x29, #-16]
	bl postOrder
	stur x0, [x29, #-48]
	ldur x0, [x29, #-48]
	bl printList
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-56]
	ldur x0, [x29, #-56]
	bl printlnInt
	ldur x0, [x29, #-48]
	bl freeList
	ldur x0, [x29, #-16]
	mov x1, #0
	bl treesearch
	stur x0, [x29, #-64]
	ldur x0, [x29, #-64]
	bl printlnInt
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-72]
	ldur x0, [x29, #-72]
	bl printlnInt
	ldur x0, [x29, #-16]
	mov x1, #10
	bl treesearch
	stur x0, [x29, #-80]
	ldur x0, [x29, #-80]
	bl printlnInt
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-88]
	ldur x0, [x29, #-88]
	bl printlnInt
	mov x9, #0
	mov x10, #2
	sub x9, x9, x10
	stur x9, [x29, #-96]
	ldur x0, [x29, #-16]
	ldur x1, [x29, #-96]
	bl treesearch
	stur x0, [x29, #-104]
	ldur x0, [x29, #-104]
	bl printlnInt
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-112]
	ldur x0, [x29, #-112]
	bl printlnInt
	ldur x0, [x29, #-16]
	mov x1, #2
	bl treesearch
	stur x0, [x29, #-120]
	ldur x0, [x29, #-120]
	bl printlnInt
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-128]
	ldur x0, [x29, #-128]
	bl printlnInt
	ldur x0, [x29, #-16]
	mov x1, #3
	bl treesearch
	stur x0, [x29, #-136]
	ldur x0, [x29, #-136]
	bl printlnInt
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-144]
	ldur x0, [x29, #-144]
	bl printlnInt
	ldur x0, [x29, #-16]
	mov x1, #9
	bl treesearch
	stur x0, [x29, #-152]
	ldur x0, [x29, #-152]
	bl printlnInt
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-160]
	ldur x0, [x29, #-160]
	bl printlnInt
	ldur x0, [x29, #-16]
	mov x1, #1
	bl treesearch
	stur x0, [x29, #-168]
	ldur x0, [x29, #-168]
	bl printlnInt
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-176]
	ldur x0, [x29, #-176]
	bl printlnInt
	ldur x0, [x29, #-16]
	mov x1, #0
	bl bintreesearch
	stur x0, [x29, #-184]
	ldur x0, [x29, #-184]
	bl printlnInt
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-192]
	ldur x0, [x29, #-192]
	bl printlnInt
	ldur x0, [x29, #-16]
	mov x1, #10
	bl bintreesearch
	stur x0, [x29, #-200]
	ldur x0, [x29, #-200]
	bl printlnInt
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-208]
	ldur x0, [x29, #-208]
	bl printlnInt
	mov x9, #0
	mov x10, #2
	sub x9, x9, x10
	stur x9, [x29, #-216]
	ldur x0, [x29, #-16]
	ldur x1, [x29, #-216]
	bl bintreesearch
	stur x0, [x29, #-224]
	ldur x0, [x29, #-224]
	bl printlnInt
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-232]
	ldur x0, [x29, #-232]
	bl printlnInt
	ldur x0, [x29, #-16]
	mov x1, #2
	bl bintreesearch
	stur x0, [x29, #-240]
	ldur x0, [x29, #-240]
	bl printlnInt
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-248]
	ldur x0, [x29, #-248]
	bl printlnInt
	ldur x0, [x29, #-16]
	mov x1, #3
	bl bintreesearch
	stur x0, [x29, #-256]
	ldur x0, [x29, #-256]
	bl printlnInt
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-264]
	ldur x0, [x29, #-264]
	bl printlnInt
	ldur x0, [x29, #-16]
	mov x1, #9
	bl bintreesearch
	stur x0, [x29, #-272]
	ldur x0, [x29, #-272]
	bl printlnInt
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-280]
	ldur x0, [x29, #-280]
	bl printlnInt
	ldur x0, [x29, #-16]
	mov x1, #1
	bl bintreesearch
	stur x0, [x29, #-288]
	ldur x0, [x29, #-288]
	bl printlnInt
	mov x9, #0
	mov x10, #999
	sub x9, x9, x10
	stur x9, [x29, #-296]
	ldur x0, [x29, #-296]
	bl printlnInt
	ldur x0, [x29, #-16]
	bl freeTree
	b .treeMain_return
.treeMain_return:
	add sp, sp, #304
	ldp x29, x30, [sp], #16
	ret
	.size treeMain, .-treeMain

	.align 2
	.global myCopy
	.type myCopy, %function
myCopy:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #80
	stur x0, [x29, #-8]
.LU106:
	ldur x9, [x29, #-8]
	mov x10, #0
	cmp x9, x10
	cset x9, eq
	stur x9, [x29, #-16]
	ldur x9, [x29, #-16]
	cmp x9, #0
	b.ne .LU107
	b .LU108
.LU107:
	mov x0, #0
	b .myCopy_return
.LU108:
	b .LU109
.LU109:
	ldur x9, [x29, #-8]
	stur x9, [x29, #-24]
	ldur x9, [x29, #-24]
	ldr x10, [x9]
	stur x10, [x29, #-32]
	mov x0, #0
	ldur x1, [x29, #-32]
	bl add
	stur x0, [x29, #-40]
	ldur x9, [x29, #-8]
	add x9, x9, #8
	stur x9, [x29, #-48]
	ldur x9, [x29, #-48]
	ldr x10, [x9]
	stur x10, [x29, #-56]
	ldur x0, [x29, #-56]
	bl myCopy
	stur x0, [x29, #-64]
	ldur x0, [x29, #-40]
	ldur x1, [x29, #-64]
	bl concatLists
	stur x0, [x29, #-72]
	ldur x0, [x29, #-72]
	b .myCopy_return
.myCopy_return:
	add sp, sp, #80
	ldp x29, x30, [sp], #16
	ret
	.size myCopy, .-myCopy

	.align 2
	.global main
	.type main, %function
main:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #128
.LU111:
	mov x9, #0
	stur x9, [x29, #-8]
	mov x9, #0
	stur x9, [x29, #-16]
	mov x9, #0
	stur x9, [x29, #-24]
	mov x9, #0
	stur x9, [x29, #-32]
	b .LU112
.LU112:
	ldur x9, [x29, #-8]
	stur x9, [x29, #-40]
	ldur x9, [x29, #-16]
	stur x9, [x29, #-48]
	ldur x9, [x29, #-24]
	stur x9, [x29, #-56]
	ldur x9, [x29, #-32]
	stur x9, [x29, #-64]
	ldur x9, [x29, #-40]
	mov x10, #10
	cmp x9, x10
	cset x9, lt
	stur x9, [x29, #-72]
	ldur x9, [x29, #-72]
	cmp x9, #0
	b.ne .LU113
	b .LU114
.LU113:
	bl readInt
	stur x0, [x29, #-80]
	ldur x0, [x29, #-48]
	ldur x1, [x29, #-80]
	bl add
	stur x0, [x29, #-88]
	ldur x0, [x29, #-88]
	bl myCopy
	stur x0, [x29, #-96]
	ldur x0, [x29, #-88]
	bl myCopy
	stur x0, [x29, #-104]
	ldur x0, [x29, #-96]
	bl quickSortMain
	stur x0, [x29, #-112]
	ldur x0, [x29, #-112]
	bl freeList
	ldur x0, [x29, #-104]
	bl treeMain
	ldur x9, [x29, #-40]
	mov x10, #1
	add x9, x9, x10
	stur x9, [x29, #-120]
	ldur x9, [x29, #-120]
	stur x9, [x29, #-8]
	ldur x9, [x29, #-88]
	stur x9, [x29, #-16]
	ldur x9, [x29, #-96]
	stur x9, [x29, #-24]
	ldur x9, [x29, #-104]
	stur x9, [x29, #-32]
	b .LU112
.LU114:
	ldur x0, [x29, #-48]
	bl freeList
	ldur x0, [x29, #-56]
	bl freeList
	ldur x0, [x29, #-64]
	bl freeList
	mov x0, #0
	b .main_return
.main_return:
	add sp, sp, #128
	ldp x29, x30, [sp], #16
	ret
	.size main, .-main

