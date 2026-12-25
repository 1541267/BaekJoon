package baekJoon.tier.sliver.five;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.Arrays;

/*
(실버 5) 좌표 정렬하기 2
https://acmicpc.net/problem/11651

시간 제한	메모리 제한	제출	정답	맞힌 사람	정답 비율
1 초	256 MB	108719	72164	61634	67.573%
문제
2차원 평면 위의 점 N개가 주어진다. 좌표를 y좌표가 증가하는 순으로, y좌표가 같으면 x좌표가 증가하는 순서로 정렬한 다음 출력하는 프로그램을 작성하시오.

입력
첫째 줄에 점의 개수 N (1 ≤ N ≤ 100,000)이 주어진다. 둘째 줄부터 N개의 줄에는 i번점의 위치 xi와 yi가 주어진다. (-100,000 ≤ xi, yi ≤ 100,000) 좌표는 항상 정수이고, 위치가 같은 두 점은 없다.

출력
첫째 줄부터 N개의 줄에 점을 정렬한 결과를 출력한다.

예제 입력 1
5
0 4
1 2
1 -1
2 2
3 3
예제 출력 1
1 -1
1 2
2 2
3 3
0 4
*/

// 두 번째 시도, 메모리	26112kb	시간 308ms
public class CoordinateSort_2 {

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

  // int[][] 를 long[] 으로 압축. 하나의 long 타입(64비트)에서 32비트씩 쪼개어 x, y 저장
  // y먼저 비교 후 x가 비교해야 하므로 y를 상위 32비트에 저장 & x는 음수 보정(offset)을 해주어 전체 값이 줄어드는 경우를 방지
  //    -> 이 문제에선 보정값이 100_000, int 전체일 경우 1L << 31
  //    --> 부호절대값 때문에 y 복원시 틀어지는 것을 방지
  // - 압축 했을 때의 이득 이유
  //  int[][]의 경우 1차 배열이 객체 헤더를 16바이트 가지고, 각 2차배열하나 마다 4바이트(1차 배열의 참조 값) + 16바이트(객체 헤더) + 8바이트(int 데이터 2개)
  //    -> 로 메모리 사용량은 16 + N(28) 이됨
  //  long[]의 경우 2차배열의 객체 생성 비용이 없어 메모리 사용량은 16 + 8N (8바이트 = long 데이터)
  //    -> 그리고 조회 시 int[][]은 2번, long[] 은 1번
  //    --> 압축 포인터를 쓰는 64비트 JVM 기준, 좌표 저장 공간이 약 3.5배 감소
  // - 정렬
  //  int[][]은 정렬 과정(좌우비교)에서 참조 위치가 뒤섞이며 연속적이지 않게 되니 CPU 캐시 친화적이지 않고
  //    -> 반대로 long[]은 값이 연속해있어 캐시 친화적
  // - 정렬 알고리즘 차이
  //  int[][] = TimSort(병합 정렬 기반), compare(o1, o2) 호출, 안정정렬 보장, 최대 참조 N/2칸
  //  long[] = Dual-Pivot QuickSort, a < b 직접 비교, 안정정렬 x, 추가 메모리 적음
  //    -> int[][]는 먼저 1차배열 접근 후 안쪽 배열(int[2]) 주소 조회, 그 다음 2차배열의 값 조회, 그리고 y 비교후 필요시 x 비교를 위해 한번 더 시도
  //    --> CPU 캐시 문제로 여기서 더 벌어짐, 호출 자체는 JIT가 최적화 할 수 있으나 메모리 조회 비용이 중요할 수 있음
  //    -> long[]은 두 숫자 조회 후 한 번만 비교
  public static void main(String[] args) throws IOException {
    int n = readNumber();

    long[] arr = new long[n];

    for (int i = 0; i < n; i++) {
      int x = readNumber();
      int y = readNumber();

      arr[i] = ((long) y << 32) + (x + 100_000);
    }

    Arrays.sort(arr);
    StringBuilder stb = new StringBuilder();

    for (long num : arr) {
      int y = (int) (num >> 32);
      int x = (int) num - 100_000;
      stb.append(x).append(" ").append(y).append("\n");
    }

    System.out.println(stb);
  }
}

// 첫 시도, 메모리 30192kb 시간 451ms
// public class CoordinateSort_2 {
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
//
//     BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
//     BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(System.out));
//
//     int n = readNumber();
//
//     int[][] arr = new int[n][2];
//
//     for (int i = 0; i < n; i++) {
//       arr[i][0] = readNumber();
//       arr[i][1] = readNumber();
//     }
//
//     Arrays.sort(arr, (o1, o2) -> {
//       int result = 0;
//
//       if (o1[1] < o2[1]) {
//         result = -1;
//       } else if (o1[1] > o2[1]) {
//         result = 1;
//       }
//
//       if (result == 0) {
//         if (o1[0] < o2[0]) {
//           result = -1;
//         } else if (o1[0] > o2[0]) {
//           result = 1;
//         }
//       }
//
//       return result;
//     });
//
//     for (int[] ints : arr) {
//       bw.write(ints[0] + " " + ints[1] + "\n");
//     }
//
//     bw.flush();
//     bw.close();
//   }
// }
