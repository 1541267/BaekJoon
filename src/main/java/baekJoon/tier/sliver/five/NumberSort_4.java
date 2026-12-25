package baekJoon.tier.sliver.five;

import java.io.DataInputStream;
import java.io.IOException;

/*
(실버 5) 11931번 수 정렬하기 4
https://acmicpc.net/problem/11931

시간 제한	메모리 제한	제출	정답	맞힌 사람	정답 비율
2 초	256 MB	22649	12268	10117	55.387%
문제
N개의 수가 주어졌을 때, 이를 내림차순으로 정렬하는 프로그램을 작성하시오.

입력
첫째 줄에 수의 개수 N(1 ≤ N ≤ 1,000,000)이 주어진다. 둘째 줄부터 N개의 줄에는 숫자가 주어진다. 이 수는 절댓값이 1,000,000보다 작거나 같은 정수이다. 수는 중복되지 않는다.

출력
첫째 줄부터 N개의 줄에 내림차순으로 정렬한 결과를 한 줄에 하나씩 출력한다.

예제 입력 1
5
1
2
3
4
5
예제 출력 1
5
4
3
2
1
*/

// 출력 최적화, 메모리 16904KB, 시간 222ms
public class NumberSort_4 {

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

  private static final byte[] outputBuffer = new byte[1 << 16];
  private static int outputPointer = 0;

  private static void flush() {
    System.out.write(outputBuffer, 0, outputPointer);
    outputPointer = 0;
  }

  private static void writeInt(int value) {
    if (outputPointer + 12 > outputBuffer.length) {
      flush();
    }

    if (value == 0) {
      outputBuffer[outputPointer++] = '0';
    } else {
      if (value < 0) {
        outputBuffer[outputPointer++] = '-';
        value = -value;
      }

      int start = outputPointer;

      while (value > 0) {
        outputBuffer[outputPointer++] = (byte) ('0' + value % 10);
        value /= 10;
      }

      // 쌓일 때 거꾸로 쌓임, 뒤집기
      for (int i = start, opp = outputPointer - 1; i < opp; i++, opp--) {
        byte temp = outputBuffer[i];
        outputBuffer[i] = outputBuffer[opp];
        outputBuffer[opp] = temp;
      }
    }
    // 처리된 숫자 마다 처리할 문자 (공백 or 개행)
    outputBuffer[outputPointer++] = '\n';
  }

  public static void main(String[] args) throws IOException {
    int n = readNumber();

    boolean[] count = new boolean[2_000_001];

    for (int i = 0; i < n; i++) {
      count[readNumber() + 1_000_000] = true;
    }

    for (int i = 2_000_000; i >= 0; i--) {
      if (count[i]) {writeInt((i - 1_000_000));}
    }
    flush();
  }
}

// 중복이 없으니 boolean[] 으로 체크
// 큰 효과 없음, 메모리 56552KB, 시간 500ms
// public class NumberSort_4 {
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
//
//     boolean[] count = new boolean[2_000_001];
//
//     for (int i = 0; i < n; i++) {
//       count[readNumber() + 1_000_000] = true;
//     }
//
//     BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(System.out));
//
//     for (int i = 2_000_000; i >= 0; i--) {
//       if (count[i]) {
//         bw.write(i - 1_000_000 + "\n");
//       }
//     }
//
//     bw.flush();
//     bw.close();
//   }
// }

// 첫 시도 통과, 메모리 62712kb, 시간 582ms
// 입력 중복 없다는걸 잊고 해결함
// public class NumberSort_4 {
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
//
//     int[] count = new int[2_000_001];
//
//     for (int i = 0; i < n; i++) {
//       count[readNumber() + 1_000_000]++;
//     }
//
//     BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(System.out));
//
//     for (int i = 2_000_000; i >= 0; i--) {
//
//       while (count[i] > 0) {
//         System.out.println("count[i] = " + count[i]);
//
//         bw.write(i - 1_000_000 + "\n");
//         count[i]--;
//       }
//     }
//     bw.flush();
//     bw.close();
//   }
// }
//
