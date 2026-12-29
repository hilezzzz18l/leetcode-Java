# Intuition

My first thought was to use a fixed-size sliding window and calculate the maximum value for each window.

However, recalculating the maximum every time the window moves can lead to unnecessary computations.

When the window slides one position to the right, only two elements change:

- One element leaves the window.
- One new element enters the window.

Therefore, we can reuse the previous maximum whenever possible and recalculate it only when necessary.

# Approach

### 1. Initialize the first window

Create a result array of size `nums.length - k + 1`.

Traverse the first `k` elements to find the maximum value and store it in `result[0]`.

### 2. Slide the window

Starting from index `k`, move the window one position to the right at each iteration.

For each iteration:

- `nums[i]` is the incoming element.
- `nums[i - k]` is the outgoing element.
- `max` is the maximum value of the previous window.

There are three possible cases.

### Case 1: The incoming element is greater than or equal to the current maximum

```java
if (nums[i] >= max) {
    max = nums[i];
}
```

We can directly update the maximum because the incoming element is at least as large as every element in the previous window.

No additional traversal is required.

### Case 2: The outgoing element is the current maximum

```java
else if (nums[i - k] == max) {
    max = Integer.MIN_VALUE;

    for (int j = i - k + 1; j <= i; j++) {
        max = Math.max(nums[j], max);
    }
}
```

Since the incoming element is smaller than the previous maximum and an occurrence of the maximum has left the window, we need to recalculate the maximum of the current window.

This also correctly handles duplicate maximum values.

### Case 3: The maximum remains unchanged

If the incoming element is smaller than the current maximum and the outgoing element is not the maximum, the previous maximum is still inside the window.

We can simply reuse it without performing any additional calculations.

### 3. Store the result

The left boundary of the current window is:

```java
i - k + 1
```

Therefore, we store the current maximum using:

```java
result[i - k + 1] = max;
```

# Example Walkthrough

```text
nums = [1, 5, 2, 3, 4, 6]
k = 3
```

| Window | Incoming | Outgoing | Action | Maximum |
|--------|----------|----------|--------|---------|
| [1,5,2] | - | - | Initialize | 5 |
| [5,2,3] | 3 | 1 | Reuse maximum | 5 |
| [2,3,4] | 4 | 5 | Recalculate maximum | 4 |
| [3,4,6] | 6 | 2 | Update maximum directly | 6 |

The final result is:

```text
[5, 5, 4, 6]
```

# Key Observation

The maximum value does not necessarily change when the sliding window moves.

We only need to traverse the entire window again when both of the following conditions are satisfied:

- The incoming element is smaller than the previous maximum.
- The outgoing element is equal to the previous maximum.

This avoids unnecessary traversals in many cases.

# Complexity

Let `n` be the length of `nums` and `k` be the window size.

- Time complexity:

  - Best case: $$O(n)$$
  - Worst case: $$O(nk)$$

The first window requires $$O(k)$$ time to initialize.

In the best case, the maximum can be updated or reused in constant time for each subsequent window.

In the worst case, such as a strictly decreasing array, the outgoing element is always the maximum.

```text
nums = [9,8,7,6,5,4,3,2,1]
k = 4
```

In this situation, we need to traverse the entire window every time it moves.

- Space complexity:

$$O(1)$$ auxiliary space, excluding the output array.

Only a few variables are required to maintain the current maximum.

# Code

```java []
class Solution {
    public int[] maxSlidingWindow(int[] nums, int k) {
        int max = Integer.MIN_VALUE;
        int[] result = new int[nums.length - k + 1];

        // Find the maximum value of the first window.
        for (int i = 0; i < k; i++) {
            max = Math.max(nums[i], max);
        }

        result[0] = max;

        // Slide the window to the right.
        for (int i = k; i < nums.length; i++) {

            // Case 1: The incoming element becomes the maximum.
            if (nums[i] >= max) {
                max = nums[i];
            }

            // Case 2: The previous maximum leaves the window.
            else if (nums[i - k] == max) {
                max = Integer.MIN_VALUE;

                // Recalculate the maximum of the current window.
                for (int j = i - k + 1; j <= i; j++) {
                    max = Math.max(nums[j], max);
                }
            }

            // Case 3: Otherwise, reuse the previous maximum.

            // Store the maximum of the current window.
            result[i - k + 1] = max;
        }

        return result;
    }
}
```
