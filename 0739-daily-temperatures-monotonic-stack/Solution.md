# Intuition

My first thought was to start from each day and keep looking forward until I found a warmer day.

However, this approach has a worst-case time complexity of $$O(n^2)$$, which could lead to a Time Limit Exceeded error.

Then I realized something interesting.

**When we compare today's temperature with tomorrow's temperature, we already know the relationship between these two days. Why not store this information and reuse it later?**

If tomorrow's temperature is lower than or equal to today's temperature, we cannot determine today's answer yet. Therefore, we can store today's index in a stack.

If tomorrow's temperature is higher, we immediately know that today's answer is `1`.

More importantly, tomorrow's temperature might also be higher than the temperatures of several previous days whose answers are still unknown.

We can go backward through these days by popping elements from the stack until we encounter a temperature greater than or equal to tomorrow's temperature.

During this process, I realized that the stack naturally becomes a **monotonic non-increasing stack**.

This allows us to avoid repeatedly scanning the same elements.

# Approach 1 – Comparing Today with Tomorrow

1. Initialize a result array with zeros and an empty stack.
2. Iterate through the array from the first day to the second-to-last day.
3. If tomorrow's temperature is lower than or equal to today's temperature, push today's index onto the stack.
4. Otherwise:
   - Set today's answer to `1`.
   - Check the previous unresolved days stored in the stack.
   - If tomorrow is warmer than the day at the top of the stack, pop its index and calculate the waiting time.
   - Stop when the stack is empty or the temperature at the top is greater than or equal to tomorrow's temperature.
5. Return the result array.

## Example

```text
temperatures = [73, 72, 71, 74]
```

| Current | Tomorrow | Stack (indices) | Result |
|---------|----------|-----------------|--------|
| 73 | 72 | [0] | [0,0,0,0] |
| 72 | 71 | [0,1] | [0,0,0,0] |
| 71 | 74 | [] | [3,2,1,0] |

When we encounter `74`:

- `71 < 74` → result[2] = 1
- `72 < 74` → result[1] = 3 - 1 = 2
- `73 < 74` → result[0] = 3 - 0 = 3

A single warmer day can resolve multiple previous days.

# Code 1 – My Original Solution

```java []
class Solution {
    public int[] dailyTemperatures(int[] temperatures) {
        int[] result = new int[temperatures.length];
        Stack<Integer> stack = new Stack<>();

        for (int i = 0; i < temperatures.length - 1; i++) {

            // Tomorrow is not warmer, so we need to keep waiting.
            if (temperatures[i + 1] <= temperatures[i]) {
                stack.push(i);
            } else {

                // Tomorrow is warmer than today.
                result[i] = 1;

                // Check previous unresolved days.
                while (!stack.isEmpty()) {
                    if (temperatures[stack.peek()] < temperatures[i + 1]) {
                        int index = stack.pop();
                        result[index] = i + 1 - index;
                    } else {
                        break;
                    }
                }
            }
        }

        return result;
    }
}
```

# Approach 2 – Simplifying the Monotonic Stack

After solving the problem, I realized that the implementation could be simplified further.

In my original solution, I compared today's temperature with tomorrow's temperature.

However, **tomorrow in the original solution is simply today in the next iteration.**

Therefore, we can use the current temperature to resolve previous days before pushing the current index onto the stack.

This eliminates the need to:

- Look ahead using `temperatures[i + 1]`.
- Handle `result[i] = 1` separately.
- Use an additional `if-else` statement inside the while loop.

## Steps

1. Iterate through all temperatures.
2. While the stack is not empty and the current temperature is higher than the temperature at the top of the stack:
   - Pop the previous index.
   - Calculate the waiting time using `i - index`.
3. Push the current index onto the stack.
4. Return the result array.

Any unresolved days will naturally retain their default value of `0`.

# Code 2 – Optimized Solution

```java []
class Solution {
    public int[] dailyTemperatures(int[] temperatures) {
        int[] result = new int[temperatures.length];
        Deque<Integer> stack = new ArrayDeque<>();

        for (int i = 0; i < temperatures.length; i++) {

            // Resolve all previous days with lower temperatures.
            while (!stack.isEmpty()
                    && temperatures[stack.peek()] < temperatures[i]) {

                int index = stack.pop();
                result[index] = i - index;
            }

            // Store the current index for future comparison.
            stack.push(i);
        }

        return result;
    }
}
```

# Why Do We Use `<` Instead of `<=`?

Consider the following example:

```text
temperatures = [73, 73, 74]
```

The expected result is:

```text
[2, 1, 0]
```

Equal temperatures cannot resolve previous days because the problem requires a strictly warmer temperature.

Both occurrences of `73` must remain unresolved until `74` appears.

Therefore, we only pop an element when we encounter a strictly higher temperature.

# Complexity

Both approaches have the same asymptotic complexity.

- Time complexity: $$O(n)$$

Although there is a while loop inside the for loop, each index is pushed onto the stack at most once and popped at most once.

Therefore, the total number of stack modifications is at most $$2n$$.

- Space complexity: $$O(n)$$

In the worst case, such as a decreasing sequence of temperatures, the stack may store up to $$n$$ indices.

# Key Takeaway

The key insight is to store the indices of unresolved days and reuse previous comparisons.

Whenever a warmer day appears, we can resolve multiple previous days at once.

This is how I arrived at the monotonic stack solution and reduced the time complexity from $$O(n^2)$$ to $$O(n)$$.
