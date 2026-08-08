#include <stdlib.h>

#include "memory.h"


// Given a pointer to the start of a chunk in memory,
// changes the available memory for the chunk given the newSize
void* reallocate(void* pointer, size_t oldSize, size_t newSize) {
    if (newSize == 0) {
        free(pointer);
        return NULL;
    }

    void* result = realloc(pointer, newSize);
    if (result == NULL)  exit(1);
    return result;
}