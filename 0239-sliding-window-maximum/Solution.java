class Solution {
    public int[] maxSlidingWindow(int[] nums, int k) {
        int max=Integer.MIN_VALUE;
        int[] result=new int[nums.length-k+1];
        for(int i=0;i<k;i++){
            max=Math.max(nums[i],max);
        }

        result[0]=max;
        for(int i=k;i<nums.length;i++){
            if (nums[i]>=max){
                max=nums[i];
            }else if (nums[i-k]==max){
                max=Integer.MIN_VALUE;
                for (int j=i-k+1;j<=i;j++){
                    max=Math.max(nums[j],max);
                }
            }
            result[i-k+1]=max;
        }

        return result;
    }
}
