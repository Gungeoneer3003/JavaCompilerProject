	.arch armv8-a

	.text
	.align 2
	.global main
	.type main, %function
main:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #48
.LU1:
	mov x9, #1
	mov x10, #2
	cmp x9, x10
	cset x9, lt
	stur x9, [x29, #-8]
	ldur x9, [x29, #-8]
	cmp x9, #0
	b.ne .LU2
	b .LU3
.LU2:
	mov x9, #2
	mov x10, #3
	add x9, x9, x10
	stur x9, [x29, #-16]
	ldur x9, [x29, #-16]
	stur x9, [x29, #-24]
	b .LU4
.LU4:
	ldur x9, [x29, #-24]
	stur x9, [x29, #-32]
	ldur x9, [x29, #-32]
	mov x10, #1
	add x9, x9, x10
	stur x9, [x29, #-40]
	ldur x0, [x29, #-40]
	bl printlnInt
	mov x0, #0
	add sp, sp, #48
	ldp x29, x30, [sp], #16
	ret
.LU3:
	mov x9, #5
	stur x9, [x29, #-24]
	b .LU4
	.size main, .-main

