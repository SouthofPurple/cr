# include <stdio.h>
# include <string.h>
# include <stdlib.h>

typedef struct Node {
    char entry[20];
    struct Node* prevNode;
    struct Node* nextNode;
} Node;

struct DLinkedList {
    Node* head;
};


Node* create(char entry[20]) {
    Node* new = (Node*)malloc(sizeof(Node));

    if (new == NULL) return NULL;

    strncpy(entry, new->entry, 20);
    new->prevNode = NULL;
    new->nextNode = NULL;
    return new;
}

void insertBeg(Node** head, char entry[20]) {

    if (*head == NULL) {
        *head = create(entry);
        return;
    }

    Node* new = create(entry);
    new->nextNode = *head;
    (**head).prevNode = new;
    *head = new;
}

void insertEnd(Node** head, char entry[20]) {

    if (*head == NULL) {
        *head = create(entry);
        return;
    }

    Node* currNode = *head;
    while (currNode->nextNode != NULL) {
        currNode = currNode->nextNode;
    }
    Node* new = create(entry);
    currNode->nextNode = new;
    new->prevNode = currNode;
}

// Inserts the node at the given index. Will be inserted at the end if size < index.
// Will be inserted at the beginning if index < 1.
void insertAtIndex(Node** head, char entry[20], int index) {
    
    if (*head == NULL) {
        *head = create(entry);
        return;
    }

    if (index < 1) {
        insertBeg(head, entry);
        return;
    }

    int i = index;
    Node* currNode = *head;
    while (i > 0 && currNode->nextNode != NULL) {
        i--;
        currNode = currNode->nextNode;
    }

    Node* new = create(entry);
    if (currNode->nextNode == NULL) {
        new->prevNode = currNode;
        currNode->nextNode = new;
    } else {
        Node* secNode = currNode->nextNode;
        new->prevNode = currNode;
        currNode->nextNode = new;
        secNode->prevNode = new;
    }

}

int main() {

}

