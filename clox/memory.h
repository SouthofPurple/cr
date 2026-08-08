#ifndef clox_memory_h
#define clox_memory_h

#include "common.h"


// Returns double the capacity,
// Unless capacity is less than 8. Then it automatically sets the capacity to 8.
// This ensures all chunks start with a capacity of 8
#define GROW_CAPACITY(capacity) ((capacity) < 8 ? 8 : (capacity)*2)


// Uses reallocate to create a new, larger array a copy data over,
// From the old array to the new array
#define GROW_ARRAY(type, pointer, oldCount, newCount) \
    (type*)reallocate(pointer, sizeof(type) * (oldCount), \
    sizeof(type) * (newCount))

// Frees the memory associated with the given array
#define FREE_ARRAY(type, pointer, oldCount) \
    reallocate(pointer, sizeof(type) * (oldCount), 0)

void* reallocate(void* pointer, size_t oldSize, size_t newSize);

#endif