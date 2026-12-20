package baekJoon.tier.sliver.five;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.Random;

/*
(실버 5) 11004번 K번째 수
https://acmicpc.net/problem/11004

시간 제한	메모리 제한	제출	정답	맞힌 사람	정답 비율
2 초	512 MB	76379	27547	19651	42.147%
문제
수 N개 A1, A2, ..., AN이 주어진다. A를 오름차순 정렬했을 때, 앞에서부터 K번째 있는 수를 구하는 프로그램을 작성하시오.

입력
첫째 줄에 N(1 ≤ N ≤ 5,000,000)과 K (1 ≤ K ≤ N)이 주어진다.

둘째에는 A1, A2, ..., AN이 주어진다. (-109 ≤ Ai ≤ 109)

출력
A를 정렬했을 때, 앞에서부터 K번째 있는 수를 출력한다.

예제 입력 1
5 2
4 1 2 3 5
예제 출력 1
2
*/

// 문제 메모리 제한 512MB
// 입력 범위가 -10억 ~ 10억, 총 20억으로, 메모리 때문에 숫자 count 배열 불가 ((20억 x 4바이트) + 객체 헤더(12바이트 + 4바이트)) = 약 8GB
// -> 정렬이 필요
// int[] 의 Arrays.sort() 는 Dual Pivot QuickSort, worst O(N²) 위험, JDK14 부턴 힙 정렬로 전환하는 안전장치, worst case 가 O(N log N), 구 버전은 O(N²)
// Integer[] 는 Timsort 사용 & worst O(N log N) 보장 하지만 이 문제에선 입력 횟수가 많아 박싱 오버헤드가 매우 큼
// 힙 정렬 -> worst case 에도 O(N log N)보장 이지만 로컬 캐시 효율이 매우 낮음 (배열 랜덤 접근)
// LSD Radix -> 전체 배열을 순차 접근 & counting sort 가 안정정렬, 전체 정렬이라 O(d(N + B)) 사실상 O(N)
// -> 실제론 k 번째 수만 필요한데 전체 정렬을 수행 해야함
// Median Pivot QuickSort -> 중복된 값이 많을 수록 partition 시 구간이 한 칸만 줄어들어 O(N²)에 재귀 깊이가 O(N)이 되어 시간 초과 가능성
// 3-way Partition QuickSort -> 랜덤 피벗 사용, partition을 작은 값 / 같음 / 큰 값 으로 나누고 값을 찾는 k 인덱스가 같은 구간 [lt, gt]안 이면 피벗을 반환
// -> 아니면 조건에 맞는 구간으로만 left / right를 좁혀 한쪽으로 반복.
// -> 한 구간으로만 이동하며 범위를 좁히기 때문에 Radix 보다 훨씬 적은 연산으로 해결

// 3 awy partition quick select
// 메모리 34180KB, 시간 360ms
public class KthNumber {

  private static final DataInputStream inputStream = new DataInputStream(System.in);
  private static final byte[] byteBuffer = new byte[1 << 16];
  private static int len = 0, ptr = 0;

  private static int readByte() throws IOException {
    if (ptr == len) {
      len = inputStream.read(byteBuffer, 0, byteBuffer.length);
      ptr = 0;
      if (len <= 0) {
        len = 0;
        return -1;
      }
    }
    return byteBuffer[ptr++];
  }

  private static int readNumber() throws IOException {
    int c = readByte();
    while (c != -1 && c <= ' ') {
      c = readByte(); // 공백, 개행 건너뜀
    }

    boolean negative = false;
    if (c == '-') {
      negative = true;
      c = readByte();
    }

    int value = 0;
    while (c >= '0' && c <= '9') {
      value = value * 10 + (c - '0');
      c = readByte();
    }
    return negative ? -value : value;
  }

  public static void main(String[] args) throws IOException {
    int n = readNumber();
    int k = readNumber();
    int[] arr = new int[n];
    for (int i = 0; i < n; i++) {
      arr[i] = readNumber();
    }

    System.out.println(quickSelectSort(arr, k - 1));
  }

  private static final Random rd = new Random();

  private static int quickSelectSort(int[] arr, int k) {
    int left = 0, right = arr.length - 1;

    while (left < right) {
      int pivot = arr[left + rd.nextInt(right - left + 1)];

      int lt = left, i = left, gt = right;

      while (i <= gt) {
        if (arr[i] < pivot) {
          swap(arr, lt++, i++);
        } else if (arr[i] > pivot) {
          swap(arr, i, gt--);
        } else {
          i++;
        }
      }

      if (k < lt) {
        right = lt - 1;
      } else if (k > gt) {
        left = gt + 1;
      } else {
        return pivot;
      }
    }
    return arr[left];
  }

  private static void swap(int[] arr, int i, int j) {
    int temp = arr[i];
    arr[i] = arr[j];
    arr[j] = temp;
  }
}

// quick select 버전, 기존에 사용하던 quick sort에서 피벗과 확인할 k - 1 요소 확인, 시간초과
// partition의 arr[j] > pivot, arr[i] <= pivot 이 조건이 비대칭적, 피벗과 같은 값이 모두 왼쪽으로 쏠리고 피벗이 한 칸씩만 줄어들어 O(N²) 가능성
// ==> 재귀 깊이가 깊어질 수 있음
// public class KthNumber {
//
//   private static final DataInputStream inputStream = new DataInputStream(System.in);
//   private static final byte[] byteBuffer = new byte[1 << 16];
//   private static int len = 0, ptr = 0;
//
//   private static int readByte() throws IOException {
//     if (ptr == len) {
//       len = inputStream.read(byteBuffer, 0, byteBuffer.length);
//       ptr = 0;
//       if (len <= 0) {
//         len = 0;
//         return -1;
//       }
//     }
//     return byteBuffer[ptr++];
//   }
//
//   private static int readNumber() throws IOException {
//     int c = readByte();
//     while (c != -1 && c <= ' ') {
//       c = readByte(); // 공백, 개행 건너뜀
//     }
//
//     boolean negative = false;
//     if (c == '-') {
//       negative = true;
//       c = readByte();
//     }
//
//     int value = 0;
//     while (c >= '0' && c <= '9') {
//       value = value * 10 + (c - '0');
//       c = readByte();
//     }
//     return negative ? -value : value;
//   }
//
//   public static void main(String[] args) throws IOException {
//     int n = readNumber();
//     int k = readNumber();
//     int[] arr = new int[n];
//     for (int i = 0; i < n; i++) {
//       arr[i] = readNumber();
//     }
//
//     quickSelectSort(arr, 0, n - 1, k - 1);
//
//     System.out.println(arr[k - 1]);
//   }
//
//   private static void quickSelectSort(int[] arr, int left, int right, int k) {
//     if (left >= right) {return;}
//
//     int pivotIndex = medianOfThree(arr, left, right);
//
//     swap(arr, left, pivotIndex);
//
//     int pivot = partition(arr, left, right);
//
//     if (pivot < k) {
//       quickSelectSort(arr, pivot + 1, right, k);
//     } else if (pivot > k) {
//       quickSelectSort(arr, left, pivot - 1, k);
//     }
//   }
//
//   private static int partition(int[] arr, int left, int right) {
//     int pivot = arr[left];
//     int i = left, j = right;
//
//     while (i < j) {
//       while (i < j && arr[j] > pivot) {j--;}
//
//       while (i < j && arr[i] <= pivot) {i++;}
//
//       if (i < j) {swap(arr, i, j);}
//     }
//
//     swap(arr, left, i);
//
//     return i;
//   }
//
//   private static int medianOfThree(int[] arr, int left, int right) {
//     int mid = left + (right - left) / 2;
//
//     if (arr[left] > arr[mid]) {swap(arr, left, mid);}
//     if (arr[left] > arr[right]) {swap(arr, left, right);}
//     if (arr[mid] > arr[right]) {swap(arr, mid, right);}
//
//     return mid;
//   }
//
//   private static void swap(int[] arr, int i, int j) {
//     int temp = arr[i];
//     arr[i] = arr[j];
//     arr[j] = temp;
//   }
// }

// 첫 시도, 메모리 55072KB, 시간 777ms
// lsd radix sort
// public class KthNumber {
//
//   private static final DataInputStream inputStream = new DataInputStream(System.in);
//   private static final byte[] byteBuffer = new byte[1 << 16];
//   private static int len = 0, ptr = 0;
//
//   private static int readByte() throws IOException {
//     if (ptr == len) {
//       len = inputStream.read(byteBuffer, 0, byteBuffer.length);
//       ptr = 0;
//       if (len <= 0) {
//         len = 0;
//         return -1;
//       }
//     }
//     return byteBuffer[ptr++];
//   }
//
//   private static int readNumber() throws IOException {
//     int c = readByte();
//     while (c != -1 && c <= ' ') {
//       c = readByte(); // 공백, 개행 건너뜀
//     }
//
//     boolean negative = false;
//     if (c == '-') {
//       negative = true;
//       c = readByte();
//     }
//
//     int value = 0;
//     while (c >= '0' && c <= '9') {
//       value = value * 10 + (c - '0');
//       c = readByte();
//     }
//     return negative ? -value : value;
//   }
//
//   public static void main(String[] args) throws IOException {
//     int n = readNumber();
//     int k = readNumber();
//     int[] arr = new int[n];
//     for (int i = 0; i < n; i++) {
//       arr[i] = readNumber();
//     }
//
//     lsd(arr, arr.length);
//     System.out.println(arr[k - 1]);
//   }
//
//   private static void lsd(int[] arr, int length) {
//     int max = arr[0], offset = arr[0];
//     for (int num : arr) {
//       max = Math.max(max, num);
//       offset = Math.min(offset, num);
//     }
//
//     max -= offset;
//     negativeValueCorrection(arr, false, -offset);
//
//     int[] countArr = new int[10];
//     int[] outputArr = new int[length];
//
//     for (int exponent = 1; (max / exponent) > 0; exponent *= 10) {
//       countSort(arr, 0, length, exponent, countArr, outputArr);
//     }
//     negativeValueCorrection(arr, true, -offset);
//   }
//
//   private static void countSort(int[] arr, int start, int end, int exponent, int[] countArr, int[] outputArr) {
//     int range = end - start;
//
//     Arrays.fill(countArr, 0);
//
//     for (int i = start; i < end; i++) {countArr[(arr[i] / exponent) % 10]++;}
//
//     for (int i = 1; i < 10; i++) {countArr[i] += countArr[i - 1];}
//
//     for (int i = end - 1; i >= start; i--) {
//       int digits = (arr[i] / exponent) % 10;
//
//       outputArr[--countArr[digits]] = arr[i];
//     }
//
//     System.arraycopy(outputArr, 0, arr, start, range);
//   }
//
//   private static void negativeValueCorrection(int[] arr, boolean isRollback, int offset) {
//     if (isRollback) {
//       for (int i = 0; i < arr.length; i++) {arr[i] -= offset;}
//     } else {
//       for (int i = 0; i < arr.length; i++) {arr[i] += offset;}
//     }
//   }
// }
