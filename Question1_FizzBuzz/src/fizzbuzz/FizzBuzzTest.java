package fizzbuzz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class FizzBuzzTest {

    // Boundary case: minimum valid input.
    @Test
    public void testMinimumInput() {
        assertEquals("1", FizzBuzz.generate(1));
    }

    // Regular numbers and comma separation.
    @Test
    public void testRegularNumbers() {
        assertEquals("1,2", FizzBuzz.generate(2));
    }

    // Equivalence class: divisible by 3.
    @Test
    public void testFizz() {
        assertEquals("1,2,Fizz", FizzBuzz.generate(3));
    }

    // Equivalence class: divisible by 5.
    @Test
    public void testBuzz() {
        assertEquals("1,2,Fizz,4,Buzz", 
                     FizzBuzz.generate(5));
    }

    // Equivalence class: divisible by both 3 and 5.
    @Test
    public void testFizzBuzz() {
        assertEquals(
            "1,2,Fizz,4,Buzz,Fizz,7,8,Fizz,Buzz,"
            + "11,Fizz,13,14,FizzBuzz",
            FizzBuzz.generate(15));
    }

    // Boundary case: maximum valid input.
    @Test
    public void testMaximumInput() {
        assertEquals(
            "1,2,Fizz,4,Buzz,Fizz,7,8,Fizz,Buzz,"
            + "11,Fizz,13,14,FizzBuzz,16,17,Fizz,19,Buzz,"
            + "Fizz,22,23,Fizz,Buzz,26,Fizz,28,29,FizzBuzz,"
            + "31,32,Fizz,34,Buzz,Fizz,37,38,Fizz,Buzz,"
            + "41,Fizz,43,44,FizzBuzz,46,47,Fizz,49,Buzz,"
            + "Fizz,52,53,Fizz,Buzz,56,Fizz,58,59,FizzBuzz,"
            + "61,62,Fizz,64,Buzz,Fizz,67,68,Fizz,Buzz,"
            + "71,Fizz,73,74,FizzBuzz,76,77,Fizz,79,Buzz,"
            + "Fizz,82,83,Fizz,Buzz,86,Fizz,88,89,FizzBuzz,"
            + "91,92,Fizz,94,Buzz,Fizz,97,98,Fizz,Buzz",
            FizzBuzz.generate(100));
    }
}