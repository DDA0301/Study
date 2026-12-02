cmake_minimum_required(VERSION 3.20)
project(cpp_core LANGUAGES CXX)
set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)

add_executable(cpp_core cpp_core.cpp)

if(MSVC)
    target_compile_options(cpp_core PRIVATE /W4)
else()
    target_compile_options(cpp_core PRIVATE -Wall -Wextra -pedantic)
endif()
