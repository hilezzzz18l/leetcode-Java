# Intuition

After solving **739. Daily Temperatures**, I realized that a monotonic stack could also be used to solve this problem.

The main difference is that this problem involves a circular array.

My initial idea was to divide the problem into two parts:

1. Find the next greater element on the right using a monotonic stack.
2. For elements that still have no answer, search from the beginning of the array to handle the circular condition.

Although this approach passed all test cases, I later realized that the remaining elements in the stack already contained all the information needed for the second traversal.

This observation allowed me to optimize the time complexity from **O(n²) to O(n)**.

---

# Approach 1: Monotonic Stack + Linear Search

## Step 1: Find the next greater element on the right

We use a monotonic stack to store the indices of elements whose next greater elements have not yet been found.

For each element:

- Compare the current value with the value at the top of the stack.
- If the current value is greater, pop the index from the stack and update its result.
- Repeat until the stack is empty or the current value is less than or equal to the value at the top.
- Push the current index into the stack.

The stack maintains a non-increasing order of values from bottom to top.

## Step 2: Why use Integer.MIN_VALUE instead of -1?

At first glance, initializing the result array with `-1` seems reasonable because the problem requires us to return `-1` when no greater element exists.

However, the input array can also contain negative numbers.

This means that `-1` itself can be a valid next greater element.

Consider the following example:

```text
nums = [3, -2, -1]
```

The correct result is:

```text
result = [-1, -1, 3]
```

Notice that the two occurrences of `-1` have different meanings.

| Element | Result | Meaning |
|---|---|---|
| 3 | -1 | No greater element exists |
| -2 | -1 | The next greater element is actually -1 |
| -1 | 3 | Found through circular traversal |

If we use `-1` to identify unresolved elements, we cannot distinguish between these two situations.

For example, during the second traversal, we might incorrectly search again for the next greater element of `-2` and replace its correct answer, `-1`, with `3`.

To avoid this ambiguity, I use:

```java
result[i] = Integer.MIN_VALUE;
```

`Integer.MIN_VALUE` is the smallest possible Java integer.

Since a next greater element must be strictly greater than the current element, `Integer.MIN_VALUE` can never be a valid next greater element.

Therefore, it is safe to use it as a marker for unresolved elements.

## Step 3: Handle the circular condition

After the first traversal, some elements may still have no answer.

For each unresolved element:

- Search from the beginning of the array up to its original position.
- Stop when the first greater element is found.
- If no greater element exists, assign `-1`.

## Code 1

```java []
class Solution {
    public int[] nextGreaterElements(int[] nums) {
        int[] result = new int[nums.length];
        Deque<Integer> stack = new ArrayDeque<>();

        // First traversal: find the next greater element on the right
        for (int i = 0; i < nums.length; i++) {
            int currentValue = nums[i];

            // Mark the current element as unresolved
            result[i] = Integer.MIN_VALUE;

            while (!stack.isEmpty() &&
                   nums[stack.peekFirst()] < currentValue) {

                int index = stack.pollFirst();
                result[index] = currentValue;
            }

            stack.push(i);
        }

        // Second traversal: handle the circular condition
        for (int i = 0; i < result.length; i++) {

            if (result[i] == Integer.MIN_VALUE) {

                // Search from the beginning of the array
                for (int j = 0; j < i; j++) {
                    if (nums[j] > nums[i]) {
                        result[i] = nums[j];
                        break;
                    }
                }
            }

            // No greater element exists
            if (result[i] == Integer.MIN_VALUE) {
                result[i] = -1;
            }
        }

        return result;
    }
}
```

## Complexity

- **Time complexity:** $$O(n^2)$$ in the worst case.

The first traversal takes O(n).

However, consider an array where all elements are equal:

```text
nums = [5, 5, 5, 5, 5]
```

No element can find a greater element during the first traversal.

During the second traversal, the total number of comparisons is:

$$0 + 1 + 2 + ... + (n-1)$$

$$= \frac{n(n-1)}{2}$$

Therefore, the worst-case time complexity is O(n²).

- **Space complexity:** $$O(n)$$

The stack can store at most n indices.

---

# Approach 2: Optimized Monotonic Stack

## Key Observation

After the first traversal, I realized something important.

**All elements that have not yet found their next greater elements are still in the stack.**

Therefore, why should we search for their answers individually?

We can simply continue traversing the array from the beginning while reusing the existing stack.

A single element may resolve multiple previously unresolved elements at once.

## Step 1: Simulate a circular array

We can traverse the array twice using a single loop.

```java
for (int i = 0; i < 2 * nums.length; i++)
```

To access the original array safely, we use the modulo operator.

```java
int currentIndex = i % nums.length;
```

For example, when the array length is 5:

| i | i % 5 | Traversal |
|---|---|---|
| 0 | 0 | First |
| 1 | 1 | First |
| 2 | 2 | First |
| 3 | 3 | First |
| 4 | 4 | First |
| 5 | 0 | Second |
| 6 | 1 | Second |
| 7 | 2 | Second |
| 8 | 3 | Second |
| 9 | 4 | Second |

This allows us to simulate a circular array without creating an additional array.

## Step 2: Maintain the monotonic stack

Whenever the current element is greater than the element at the top of the stack, we pop the index and update its result.

```java
while (!stack.isEmpty() &&
       nums[stack.peekFirst()] < currentValue) {

    int index = stack.pollFirst();
    result[index] = currentValue;
}
```

We use `<` because the problem requires a strictly greater element.

Equal elements must remain in the stack.

## Step 3: Push elements only during the first traversal

```java
if (i < nums.length) {
    result[currentIndex] = -1;
    stack.push(i);
}
```

This condition serves three purposes:

- Prevents duplicate indices from being pushed into the stack.
- Prevents previously calculated answers from being overwritten.
- Initializes unresolved elements with the default answer of `-1`.

## Why is Integer.MIN_VALUE no longer necessary?

In the first approach, we used the result array to determine whether an element was unresolved.

In the optimized approach, the stack itself keeps track of unresolved elements.

Once an index is popped from the stack, its answer has been found and will never be updated again.

Even if the correct next greater element is `-1`, there is no ambiguity because we no longer use the result value to determine whether an element has been resolved.

Therefore, we can safely initialize each result with `-1`.

---

# Example Walkthrough

```text
nums = [3, 5, 4, 1, 2]
```

The stack stores indices. For readability, the following tables display their corresponding values from bottom to top.

## First Traversal

| Current | Popped | Stack | Result |
|---|---|---|---|
| 3 | None | [3] | [-1, _, _, _, _] |
| 5 | 3 | [5] | [5, -1, _, _, _] |
| 4 | None | [5, 4] | [5, -1, -1, _, _] |
| 1 | None | [5, 4, 1] | [5, -1, -1, -1, _] |
| 2 | 1 | [5, 4, 2] | [5, -1, -1, 2, -1] |

Here, `_` represents an index that has not yet been processed.

After the first traversal, three elements are still waiting for their answers:

```text
Stack = [5, 4, 2]
```

## Second Traversal

| Current | Popped | Stack | Result |
|---|---|---|---|
| 3 | 2 | [5, 4] | [5, -1, -1, 2, 3] |
| 5 | 4 | [5] | [5, -1, 5, 2, 3] |
| 4 | None | [5] | [5, -1, 5, 2, 3] |
| 1 | None | [5] | [5, -1, 5, 2, 3] |
| 2 | None | [5] | [5, -1, 5, 2, 3] |

The remaining element, `5`, has no greater element in the array.

Its result remains `-1`.

### Final Result

```text
[5, -1, 5, 2, 3]
```

---

# Code 2

```java []
class Solution {
    public int[] nextGreaterElements(int[] nums) {
        int[] result = new int[nums.length];
        Deque<Integer> stack = new ArrayDeque<>();

        // Traverse the array twice to simulate a circular array
        for (int i = 0; i < 2 * nums.length; i++) {

            int currentIndex = i % nums.length;
            int currentValue = nums[currentIndex];

            // Resolve all smaller elements waiting in the stack
            while (!stack.isEmpty() &&
                   nums[stack.peekFirst()] < currentValue) {

                int index = stack.pollFirst();
                result[index] = currentValue;
            }

            // Initialize and push each index only once
            if (i < nums.length) {
                result[currentIndex] = -1;
                stack.push(i);
            }
        }

        return result;
    }
}
```

# Complexity

- **Time complexity:** $$O(n)$$

Although there is a `while` loop inside the `for` loop, each index is pushed onto the stack exactly once and popped at most once.

| Operation | Maximum Number of Executions |
|---|---|
| Outer loop | 2n |
| Stack push | n |
| Stack pop | n |

Therefore, the total time complexity remains linear.

$$O(2n + n + n) = O(n)$$

- **Space complexity:** $$O(n)$$

The monotonic stack can contain at most n indices.

---

# Comparison

| | Approach 1 | Approach 2 |
|---|---|---|
| Technique | Stack + Linear Search | Monotonic Stack + Modulo |
| Worst-case Time | O(n²) | O(n) |
| Auxiliary Space | O(n) | O(n) |
| Runtime | 3 ms | 4 ms |
| Beats | 98.32% | 95.02% |
| Memory | 48.46 MB | 48.38 MB |
| Test Cases | 223/223 | 223/223 |

Interestingly, my first solution achieved a slightly faster runtime on LeetCode.

However, individual runtime measurements can vary depending on test cases and execution conditions.

The second approach provides a stronger worst-case performance guarantee and scales better as the input size increases.

# Final Thoughts

The most important lesson I learned from this problem is that the stack preserves useful information after the first traversal.

Every remaining index represents an unresolved element.

By reusing this information, we can eliminate repeated searches and reduce the worst-case time complexity from O(n²) to O(n).
