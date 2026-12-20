package baekJoon.tier.sliver.five;

import java.io.DataInputStream;
import java.io.IOException;

/*
(실버 5) 11728번 배열 합치기
https://acmicpc.net/problem/11728

시간 제한	메모리 제한	제출	정답	맞힌 사람	정답 비율
1.5 초	256 MB	53978	26462	17754	47.595%
문제
정렬되어있는 두 배열 A와 B가 주어진다. 두 배열을 합친 다음 정렬해서 출력하는 프로그램을 작성하시오.

입력
첫째 줄에 배열 A의 크기 N, 배열 B의 크기 M이 주어진다. (1 ≤ N, M ≤ 1,000,000)

둘째 줄에는 배열 A의 내용이, 셋째 줄에는 배열 B의 내용이 주어진다. 배열에 들어있는 수는 절댓값이 109보다 작거나 같은 정수이다.

출력
첫째 줄에 두 배열을 합친 후 정렬한 결과를 출력한다.

예제 입력 1 
2 2
3 5
2 9
예제 출력 1 
2 3 5 9
예제 입력 2 
2 1
4 7
1
예제 출력 2 
1 4 7
예제 입력 3 
4 3
2 3 5 9
1 4 7
예제 출력 3 
1 2 3 4
*/

// Buffer를 사용한 출력 개선, 메모리 24476KB, 시간 338ms
public class MergingArrays {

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
    outputBuffer[outputPointer++] = ' ';
  }

  public static void main(String[] args) throws IOException {
    int n = readNumber();
    int m = readNumber();

    int[] arr1 = new int[n];
    int[] arr2 = new int[m];

    for (int i = 0; i < n; i++) {
      arr1[i] = readNumber();
    }

    for (int i = 0; i < m; i++) {
      arr2[i] = readNumber();
    }

    int i = 0, j = 0;

    while (i < n && j < m) {
      if (arr1[i] < arr2[j]) {
        writeInt(arr1[i++]);
      } else {
        writeInt(arr2[j++]);
      }
    }

    if (i < n) {
      while (i < n) {
        writeInt(arr1[i++]);
      }
    } else {
      while (j < m) {
        writeInt(arr2[j++]);
      }
    }
    flush();
    System.out.flush();
  }
}

// 첫 해결, 123496KB, 시간 596ms
// public class MergingArrays {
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
//     int m = readNumber();
//
//     int[] arr1 = new int[n];
//     int[] arr2 = new int[m];
//
//     for (int i = 0; i < n; i++) {
//       arr1[i] = readNumber();
//     }
//
//     for (int i = 0; i < m; i++) {
//       arr2[i] = readNumber();
//     }
//
//     int i = 0, j = 0;
//
//     StringBuilder stb = new StringBuilder();
//
//     while (i < n && j < m) {
//       if (arr1[i] < arr2[j]) {
//         stb.append(arr1[i++]);
//       } else {
//         stb.append(arr2[j++]);
//       }
//       stb.append(" ");
//     }
//
//     if (i < n) {
//       while (i < n) {
//         stb.append(arr1[i++]).append(" ");
//       }
//     } else {
//       while (j < m) {
//         stb.append(arr2[j++]).append(" ");
//       }
//     }
//     System.out.println(stb);
//   }
// }