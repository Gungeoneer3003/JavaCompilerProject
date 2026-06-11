	.arch armv8-a

	.text
	.align 2
	.global function
	.type function, %function
function:
	stp x29, x30, [sp, #-16]!
	stp x19, x20, [sp, #-16]!
	mov x29, sp
	mov x19, x0
.LU1:
	mov x16, x19
	mov x17, #0
	cmp x16, x17
	cset x16, le
	mov x9, x16
	mov x16, x9
	cmp x16, #0
	b.ne .LU2
	b .LU3
.LU2:
	mov x0, #0
	b .function_return
.LU3:
	b .LU4
.LU4:
	mov x16, #0
	mov x9, x16
	b .LU5
.LU5:
	mov x16, x9
	mov x20, x16
	mov x16, x19
	mov x17, x19
	mul x16, x16, x17
	mov x9, x16
	mov x16, x20
	mov x17, x9
	cmp x16, x17
	cset x16, lt
	mov x9, x16
	mov x16, x9
	cmp x16, #0
	b.ne .LU6
	b .LU7
.LU6:
	mov x16, x20
	mov x17, x19
	add x16, x16, x17
	mov x9, x16
	mov x0, x9
	bl printInt
	mov x16, x20
	movz x17, #1
	add x16, x16, x17
	mov x9, x16
	mov x16, x9
	mov x9, x16
	b .LU5
.LU7:
	mov x16, x19
	movz x17, #1
	sub x16, x16, x17
	mov x9, x16
	mov x0, x9
	bl function
	mov x9, x0
	mov x0, x9
	b .function_return
.function_return:
	ldp x19, x20, [sp], #16
	ldp x29, x30, [sp], #16
	ret
	.size function, .-function

	.align 2
	.global main
	.type main, %function
main:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
.LU9:
	bl readInt
	mov x9, x0
	mov x0, x9
	bl function
	mov x0, #0
	bl printlnInt
	mov x0, #0
	b .main_return
.main_return:
	ldp x29, x30, [sp], #16
	ret
	.size main, .-main

