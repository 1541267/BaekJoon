package baekJoon.tier.sliver.five;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.Arrays;

/*
(실버 5) 18511번 큰 수 구성하기
https://acmicpc.net/problem/18511

시간 제한	메모리 제한	제출	정답	맞힌 사람	정답 비율
1 초	256 MB	10632	3379	2677	32.331%
문제
N보다 작거나 같은 자연수 중에서, 집합 K의 원소로만 구성된 가장 큰 수를 출력하는 프로그램을 작성하시오. K의 모든 원소는 1부터 9까지의 자연수로만 구성된다.

예를 들어 N=657이고, K={1, 5, 7}일 때 답은 577이다.

입력
첫째 줄에 N, K의 원소의 개수가 공백을 기준으로 구분되어 자연수로 주어진다. (10 ≤ N ≤ 100,000,000, 1 ≤ K의 원소의 개수 ≤ 3) 둘째 줄에 K의 원소들이 공백을 기준으로 구분되어 주어진다. 각 원소는 1부터 9까지의 자연수다.

단, 항상 K의 원소로만 구성된 N보다 작거나 같은 자연수를 만들 수 있는 경우만 입력으로 주어진다.

출력
첫째 줄에 N보다 작거나 같은 자연수 중에서, K의 원소로만 구성된 가장 큰 수를 출력한다.

예제 입력 1
657 3
1 5 7
예제 출력 1
577
*/

public class ConstructingLargeNumber {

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

    int[] elements = new int[3];

    for (int i = 0; i < k; i++) {
      elements[i] = readNumber();
    }

    Arrays.sort(elements);

    System.out.println(calc(n, 0, 0, elements));
  }

  private static int calc(int n, int x, int attemp, int[] elements) {
    if (n < x) {return 0;}

    int result = 0;

    for (int element : elements) {
      int next = (int) (x + (element * Math.pow(10, attemp)));

      if (next == n) {return next;}
      if (element == 0 || next > n) {continue;}

      result = Math.max(result, Math.max(next, calc(n, next, attemp + 1, elements)));
    }
    return result;
  }
}
