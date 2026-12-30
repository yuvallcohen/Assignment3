package fizzbuzz;

public class FizzBuzz {

    public static String generate(int n) {

        StringBuilder result = new StringBuilder();

        for (int i = 1; i <= n; i++) {

            if (i > 1) {
                result.append(",");
            }

            if (i % 3 == 0 && i % 5 == 0) {
                result.append("FizzBuzz");
            } else if (i % 3 == 0) {
                result.append("Fizz");
            } else if (i % 5 == 0) {
                result.append("Buzz");
            } else {
                result.append(i);
            }
        }

        return result.toString();
    }
}