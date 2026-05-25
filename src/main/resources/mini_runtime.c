#include <inttypes.h>
#include <stdint.h>
#include <stdio.h>

void printInt(int64_t value) {
    printf("%" PRId64 " ", value);
    fflush(stdout);
}

void printlnInt(int64_t value) {
    printf("%" PRId64 "\n", value);
    fflush(stdout);
}

int64_t readInt(void) {
    int64_t value = 0;

    if (scanf("%" SCNd64, &value) != 1) {
        return 0;
    }

    return value;
}
