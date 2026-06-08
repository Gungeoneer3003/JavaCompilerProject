	.arch armv8-a

	.text
	.align 2
	.global main
	.type main, %function
main:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
.LU1:
	mov x0, #42
	bl printlnInt
	mov x0, #0
	b .main_return
.main_return:
	ldp x29, x30, [sp], #16
	ret
	.size main, .-main

