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
