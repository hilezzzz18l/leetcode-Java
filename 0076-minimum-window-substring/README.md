# 76. Minimum Window Substring

[LeetCode problem](https://leetcode.com/problems/minimum-window-substring/) · Hard · Java · Sliding Window

## Intuition

If `t = "AABC"`, the window `"ABC"` contains every distinct letter we need, but it is still missing one `A`. This gives us two checks. A pair of sets tells us when every required letter is present. Two frequency arrays tell us whether we have enough copies of each letter.

The tricky part is deciding when to stop shrinking. A window that is longer than the best one so far can still contain a shorter answer. I keep moving the left boundary until the window loses a required copy.

## Approach

1. Count the letters of `t` in `num1` and store their distinct indices in `set1`. Move `start` past any leading letters that do not occur in `t`.
2. Expand the window by moving `i` to the right. For each target letter, increment its count in `num2` and add its index to `set2`.
3. Since `set2` only contains indices from `set1`, equal set sizes mean every required letter is present. Check that `num2[j] >= num1[j]` for every index.
4. While the window is valid, save it if it is at least as short as the best one so far. Then remove the leftmost letter, deleting its index from `set2` if its count reaches zero. Skip any letters that do not occur in `t` and check the counts again.

### Why check again after each removal?

For `s = "AAABC"` and `t = "AABC"`, the first valid window ends at index 4.

| Window | Copies of A | Action |
| --- | ---: | --- |
| `AAABC` | 3 | Save length 5, then remove one A. |
| `AABC` | 2 | Save length 4, then remove one A. |
| `ABC` | 1 | Stop shrinking. One A is missing. |

When the count drops to exactly two, the window still covers the target. Skipping that window would miss the answer.

For each right endpoint, once a required letter is missing, moving the left boundary farther right cannot restore it. We can safely expand again. Any earlier start we already discarded belonged to a valid window with an earlier endpoint, so keeping that start could only give us a longer window.

## Complexity

Let `n = s.length()` and `m = t.length()`.

- **Time** — The window scan takes O(n + m). Each pointer moves forward at most n times, and each frequency check examines at most 128 entries. In Java 17, saving a substring can copy its characters. If L is the total number of characters copied, this implementation takes O(n + m + L) time, or **O(m + n²)** in the worst case. For example, a long run of A's followed by B with `t = "AB"` produces successively shorter matches.
- **Space** — The two arrays and sets use O(1) space for the fixed alphabet. The candidate strings can occupy O(n) live space.

Storing only the best start and length during the scan and calling `substring` once at the end would give O(n + m) total time.

## Code

```java
import java.util.HashSet;
import java.util.Set;

class Solution {
    public String minWindow(String s, String t) {
        if (t.length() > s.length()) return "";

        int[] num1 = new int[128];
        int[] num2 = new int[128];
        Set<Integer> set1 = new HashSet<>();
        Set<Integer> set2 = new HashSet<>();

        for (int i = 0; i < t.length(); i++) {
            num1[t.charAt(i) - 'A']++;
            set1.add(t.charAt(i) - 'A');
        }

        int start = 0;
        while (start < s.length() && num1[s.charAt(start) - 'A'] <= 0) {
            start++;
        }

        String result = "";
        int resultLength = Integer.MAX_VALUE;

        for (int i = 0; i < s.length(); i++) {
            if (set1.contains(s.charAt(i) - 'A')) {
                set2.add(s.charAt(i) - 'A');
                num2[s.charAt(i) - 'A']++;
            }

            // All distinct target letters must be present before we check counts.
            if (set1.size() == set2.size()) {
                boolean find = true;
                while (find) {
                    for (int j = 0; j < 128; j++) {
                        if (num1[j] > num2[j]) {
                            find = false;
                            break;
                        }
                    }

                    if (find) {
                        // Record this window before removing its leftmost letter.
                        if (resultLength >= i - start + 1) {
                            result = s.substring(start, i + 1);
                            resultLength = i - start + 1;
                        }
                        // Shrink the window from the left and update the frequency array and set.
                        int index = s.charAt(start) - 'A';
                        if (set1.contains(index)) {
                            num2[index]--;
                            if (num2[index] == 0) {
                                set2.remove(index);
                            }
                        }
                        start++;

                        // Skip only letters that never appear in t.
                        while (start < i && num1[s.charAt(start) - 'A'] == 0) {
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
