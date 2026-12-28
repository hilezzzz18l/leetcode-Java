# Intuition

My first thought was to use a sliding window to find the shortest substring containing all the characters of `t`.

The main challenge is handling duplicate characters.

For example, if `t = "AABC"`, a window containing `"ABC"` has all the distinct target characters, but it still needs one more `A`.

Therefore, I divided the validation process into two steps:

- Use two HashSets to check whether all distinct target characters are present.
- Use two frequency arrays to check whether each character appears enough times.

Once the window satisfies both conditions, we can shrink it from the left to find the minimum valid window.

# Approach

### 1. Initialize the data structures

- `num1` stores the required frequency of each character in `t`.
- `num2` stores the frequency of target characters in the current window.
- `set1` stores all distinct characters in `t`.
- `set2` stores all distinct target characters currently present in the window.
- `start` represents the left boundary of the sliding window.
- `i` represents the right boundary.

### 2. Initialize the left boundary

Move `start` forward until we encounter a character that exists in `t`.

This allows us to skip unnecessary leading characters.

### 3. Expand the window

Move the right pointer `i` forward.

If the current character exists in `set1`, add it to `set2` and increase its frequency in `num2`.

### 4. Check whether the window is valid

Since we only add target characters to `set2`, the following condition guarantees that all distinct target characters are present.

```java
set1.size() == set2.size()
```

However, duplicate characters still need to be checked.

We iterate through the frequency arrays to verify that:

```java
num2[j] >= num1[j]
```

If this condition holds for every character, the current window is valid.

### 5. Shrink the window

While the current window is valid:

- Update the minimum window if the current window is shorter than or equal to the previous result.
- Remove the leftmost character from the window.
- Decrease its frequency in `num2`.
- Remove it from `set2` if its frequency becomes zero.
- Move the left pointer forward.
- Skip characters that do not exist in `t`.

Repeat this process until the window becomes invalid.

Then continue expanding the window.

# Example Walkthrough

```text
s = "AAABC"
t = "AABC"
```

The required frequencies are:

| Character | Required Frequency |
|-----------|--------------------|
| A | 2 |
| B | 1 |
| C | 1 |

### Expanding the window

| Window | A | B | C | Valid |
|--------|---|---|---|-------|
| A | 1 | 0 | 0 | No |
| AA | 2 | 0 | 0 | No |
| AAA | 3 | 0 | 0 | No |
| AAAB | 3 | 1 | 0 | No |
| AAABC | 3 | 1 | 1 | Yes |

The first valid window is `"AAABC"` with a length of 5.

### Shrinking the window

| Window | A | B | C | Valid | Minimum Length |
|--------|---|---|---|-------|----------------|
| AAABC | 3 | 1 | 1 | Yes | 5 |
| AABC | 2 | 1 | 1 | Yes | 4 |
| ABC | 1 | 1 | 1 | No | 4 |

After removing the first `A`, the window is still valid.

After removing the second `A`, the window becomes invalid because we need at least two occurrences of `A`.

The final answer is:

```text
"AABC"
```

### Key Observation

Even if the current valid window is longer than the previously recorded minimum window, we should continue shrinking it.

A longer valid window may still contain a shorter valid substring.

# Complexity

Let `n` be the length of `s` and `m` be the length of `t`.

- Time complexity:

The sliding window traversal takes $$O(n + m)$$ because both pointers only move forward, and the frequency array has a fixed size of 128.

However, Java's `substring()` method may copy characters each time a new result is recorded.

Therefore, the overall worst-case time complexity of this implementation is $$O(n^2 + m)$$.

This can be optimized to $$O(n + m)$$ by storing only the starting index and minimum length, then calling `substring()` once at the end.

- Space complexity:

$$O(1)$$ auxiliary space for the frequency arrays and HashSets because the character set is fixed.

The candidate substring may require an additional $$O(n)$$ space.

# Code

```java []
class Solution {
    public String minWindow(String s, String t) {
        if (t.length() > s.length()) return "";

        int[] num1 = new int[128];
        int[] num2 = new int[128];

        Set<Integer> set1 = new HashSet<>();
        Set<Integer> set2 = new HashSet<>();

        // Store the required frequencies and distinct target characters.
        for (int i = 0; i < t.length(); i++) {
            num1[t.charAt(i) - 'A']++;
            set1.add(t.charAt(i) - 'A');
        }

        int start = 0;

        // Skip leading characters that do not exist in t.
        while (start < s.length()
                && num1[s.charAt(start) - 'A'] <= 0) {
            start++;
        }

        String result = "";
        int resultLength = Integer.MAX_VALUE;

        for (int i = 0; i < s.length(); i++) {

            // Expand the window and update character frequencies.
            if (set1.contains(s.charAt(i) - 'A')) {
                set2.add(s.charAt(i) - 'A');
                num2[s.charAt(i) - 'A']++;
            }

            // Check whether all distinct target characters are present.
            if (set1.size() == set2.size()) {
                boolean find = true;

                while (find) {

                    // Check whether each character appears enough times.
                    for (int j = 0; j < 128; j++) {
                        if (num1[j] > num2[j]) {
                            find = false;
                            break;
                        }
                    }

                    if (find) {

                        // Update the minimum valid window.
                        if (resultLength >= i - start + 1) {
                            result = s.substring(start, i + 1);
                            resultLength = i - start + 1;
                        }

                        // Remove the leftmost character and update its frequency.
                        int index = s.charAt(start) - 'A';

                        if (set1.contains(index)) {
                            num2[index]--;

                            // Remove the character if it no longer exists
                            // in the current window.
                            if (num2[index] == 0) {
                                set2.remove(index);
                            }
                        }

                        start++;

                        // Skip characters that do not exist in t.
                        while (start < i &&
                               num1[s.charAt(start) - 'A'] == 0) {
                            start++;
                        }
                    }
                }
            }
        }

        return result;
    }
}
```
