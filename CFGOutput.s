	.arch armv8-a

	.text
	.align 2
	.global main
	.type main, %function
main:
	stp x29, x30, [sp, #-16]!
	mov x29, sp
	sub sp, sp, #16
.LU1:
	// stack slot %x at [x29, #-8]
	mov x10, #17
	sub x9, x29, #8
	str x10, [x9]
	sub x9, x29, #8
	ldr x10, [x9]
	stur x10, [x29, #-16]
	ldur x0, [x29, #-16]
	bl printInt
	mov x0, #0
	add sp, sp, #16
	ldp x29, x30, [sp], #16
	ret
	.size main, .-main

