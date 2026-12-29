# Intuition

In my previous solution, I maintained the maximum value of the current sliding window.

Whenever the maximum element left the window, I had to traverse the entire window again to find the new maximum.

Although this solution passed all test cases, its worst-case time complexity was O(nk).

I started thinking about whether I could store the potential maximum candidates in advance.

The key observation is that if a new element is greater than or equal to an older element, the older element can never be a better maximum candidate because the new element is at least as large and will leave the window later.

This leads to a monotonically decreasing deque.

# Approach

### 1. Store indices in the deque

Store array indices instead of actual values.

This allows us to:

- Access the corresponding values for comparison.
- Determine whether an element has expired.
- Handle duplicate values correctly.

### 2. Remove expired elements from the front

The left boundary of the current window is:

```java
i - k + 1
```

If the index at the front of the deque is smaller than the left boundary, remove it.

```java
if (i >= k && deque.peekFirst() < i - k + 1) {
    deque.pollFirst();
}
```

### 3. Remove unnecessary candidates from the back

Remove all elements from the back whose values are less than or equal to the incoming element.

```java
while (!deque.isEmpty() &&
       nums[deque.peekLast()] <= nums[i]) {
    deque.pollLast();
}
```

These elements will never be needed as maximum candidates because the incoming element is at least as large and expires later.

### 4. Add the current index

```java
deque.offer(i);
```

The corresponding values in the deque remain strictly decreasing from front to back.

### 5. Record the maximum value

Once the first complete window has been formed, the front of the deque always contains the index of the current maximum.

```java
if (i >= k - 1) {
    result[i - k + 1] = nums[deque.peekFirst()];
}
```

# Example Walkthrough

```text
nums = [3,1,2,5,4,3,2]
k = 3
```

| Incoming | Current Window | Deque Indices | Deque Values | Maximum |
|----------|----------------|---------------|--------------|---------|
| 3 | [3] | [0] | [3] | - |
| 1 | [3,1] | [0,1] | [3,1] | - |
| 2 | [3,1,2] | [0,2] | [3,2] | 3 |
| 5 | [1,2,5] | [3] | [5] | 5 |
| 4 | [2,5,4] | [3,4] | [5,4] | 5 |
| 3 | [5,4,3] | [3,4,5] | [5,4,3] | 5 |
| 2 | [4,3,2] | [4,5,6] | [4,3,2] | 4 |

Output:

```text
[3,5,5,5,4]
```

# Key Observations

### Why can we remove smaller elements?

Consider the following window:

```text
[3, 1, 2]
```

The element `2` is greater than `1` and appears later.

As long as `1` remains inside a future window, `2` will also be present.

Therefore, `1` can safely be removed from the deque.

### Why is the deque size dynamic?

The sliding window has a fixed size of `k`, but the deque only stores potential maximum candidates.

| Window | Deque Values |
|--------|--------------|
| [1,2,3] | [3] |
| [3,2,1] | [3,2,1] |
| [3,1,2] | [3,2] |

The deque can contain anywhere from 1 to k elements after processing each incoming element.

# Complexity

- Time complexity: $$O(n)$$

Although there is a nested while loop, each index is inserted into the deque exactly once and removed at most once.

- At most n insertions.
- At most n removals in total.

Therefore, the total number of insertion and removal operations is bounded by 2n.

Each deque operation takes amortized constant time, resulting in an overall linear time complexity.

- Space complexity: $$O(k)$$

In the worst case, the input array is strictly decreasing, and the deque stores all k indices of the current window.

The output array is excluded from the auxiliary space complexity.

# Performance Comparison

| Approach | Worst-Case Time | Extra Space | Runtime |
|----------|-----------------|-------------|---------|
| Previous Solution | O(nk) | O(1) | 2582 ms |
| Monotonic Deque | O(n) | O(k) | 28 ms |

Both solutions passed all 53 test cases.

The optimized solution was approximately 92 times faster in these two submissions.

# Code

```java []
class Solution {
    public int[] maxSlidingWindow(int[] nums, int k) {
        int[] result = new int[nums.length - k + 1];
        Deque<Integer> deque = new ArrayDeque<>();

        for (int i = 0; i < nums.length; i++) {

            // Remove expired indices from the front.
            if (i >= k && deque.peekFirst() < i - k + 1) {
                deque.pollFirst();
            }

            // Remove smaller or equal elements from the back.
            while (!deque.isEmpty() &&
                   nums[deque.peekLast()] <= nums[i]) {
                deque.pollLast();
            }

            // Add the current index.
            deque.offer(i);

            // Record the maximum of the current window.
            if (i >= k - 1) {
                result[i - k + 1] = nums[deque.peekFirst()];
            }
        }

        return result;
    }
}
```
