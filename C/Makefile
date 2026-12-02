CC=gcc
CFLAGS=-std=c11 -Wall -Wextra -pedantic
TARGET=c_core

all: $(TARGET)

$(TARGET): c_core.c
	$(CC) $(CFLAGS) c_core.c -o $(TARGET)

clean:
	rm -f $(TARGET) $(TARGET).exe c_demo.txt

run: $(TARGET)
	./$(TARGET)
