package baekJoon.tier.sliver.five;

import java.io.DataInputStream;
import java.io.IOException;

/*
  (실버 5) 10815번 숫자 카드
  https://acmicpc.net/problem/10815

  시간 제한	메모리 제한	제출	정답	맞힌 사람	정답 비율
  2 초	256 MB	157289	69474	50834	43.671%
  문제
  숫자 카드는 정수 하나가 적혀져 있는 카드이다. 상근이는 숫자 카드 N개를 가지고 있다. 정수 M개가 주어졌을 때, 이 수가 적혀있는 숫자 카드를 상근이가 가지고 있는지 아닌지를 구하는 프로그램을 작성하시오.

  입력
  첫째 줄에 상근이가 가지고 있는 숫자 카드의 개수 N(1 ≤ N ≤ 500,000)이 주어진다. 둘째 줄에는 숫자 카드에 적혀있는 정수가 주어진다. 숫자 카드에 적혀있는 수는 -10,000,000보다 크거나 같고, 10,000,000보다 작거나 같다. 두 숫자 카드에 같은 수가 적혀있는 경우는 없다.

  셋째 줄에는 M(1 ≤ M ≤ 500,000)이 주어진다. 넷째 줄에는 상근이가 가지고 있는 숫자 카드인지 아닌지를 구해야 할 M개의 정수가 주어지며, 이 수는 공백으로 구분되어져 있다. 이 수도 -10,000,000보다 크거나 같고, 10,000,000보다 작거나 같다

  출력
  첫째 줄에 입력으로 주어진 M개의 수에 대해서, 각 수가 적힌 숫자 카드를 상근이가 가지고 있으면 1을, 아니면 0을 공백으로 구분해 출력한다.

  예제 입력 1
  5
  6 3 2 10 -10
  8
  10 9 -5 2 3 4 5 -10
  예제 출력 1
  1 0 0 1 1 0 0 1
*/

/*
  출력 최적화 이후 추가 개선, 메모리 18984KB, 시간 149ms
  - 구조
    입력엔 중복이 없고 출력 목표엔 중복 개수 체크가 없어 비트마스크 사용이 가능
    카드의 수를 버킷과 비트마스크로 담음
    버킷의 인덱스를 long 타입(64, >> 6) 만큼 나누기 때문에 bucket의 크키가 감소 = 사용 메모리 감소
  - 저장
    long[] 버킷으로 인덱스는 x >> 6 (long 타입의 64비트), 주어진 수가 몇 번째 버킷에 있는지
    bucket[x >> 6] |= 1L << x, 1L << x에서 x는 시프트 연산자가 자동으로 타입에 맞는 비트 수 만큼만 읽음
    -> 최대 시프트량 long = (64비트) 0 ~ 63, int = (32비트) 0 ~ 31
    -> 따라서 x는 자동으로 (x % 63) 이 되어 연산 진행
    -> 결과로 해당 버킷에 들어가는 수가 해당 칸(버킷)에 몇 번째 비트인지 마스크
    -> ex) x = 130, 아직 저장된 값이 없을 때.
    --> bucket[130 >> 6] |= 1L << 130;
    --> bucket[2] |= 1L << 2; => long[2] |= 4;
    --> 비트, 0000 |= 0100; 결과로 bucket[2]에는 0100 (4)가 저장
  - 조회
    & 조건으로 존재 유무 파악, bucket[x >> 6] & (1L << x)
    -> ex) 130 조회시
    --> 다른 수가 저장 되어 있더라도 and 조건으로,버킷의 0100 ... 1100, 에서 1L << x 인 비트 0100, 1을 반환
*/

public class CardNumber {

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

    long[] first = new long[(20_000_001 >> 6) + 1];

    for (int i = 0; i < n; i++) {
      int x = readNumber() + 10_000_000;
      first[x >> 6] |= 1L << x;
    }
    int m = readNumber();

    byte[] result = new byte[m * 2];
    int position = 0;

    for (int i = 0; i < m; i++) {
      int y = readNumber() + 10_000_000;
      result[position++] = (byte) ((first[y >> 6] & (1L << y)) != 0 ? '1' : '0');
      result[position++] = ' ';
    }

    System.out.write(result, 0, position - 1);
    System.out.flush();
  }
}

// 추가 개선 해결, 메모리 35952KB, 시간 190ms
// 1:  기존 출력 => 매번 print() = 최대 100만번 호출, 호출마다 printStream 동기화 & 문자 인코딩 반복
// 2:  기존 StringBuilder -> append() = 내부 버퍼, toString()으로 String 객체 1회 생성, PrintStream 의 print() 에서 문자 -> 바이트 인코딩
// -> ufferedOutputStream 버퍼 -> fileOutputStream -> OS 출력
// 3: 원하는 결과 출력이 0, 1, ' ' 로 ascii로 사용 가능
// -> String, char 변환과 인코딩 단계 없이 아스키코드 바이트 값을 byte[] 에 저장
// -> write()로 한 번에 출력 & flush()로 버퍼 를 비움
// -> 입력의 readNumber()와 같은 원리
// public class CardNumber {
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
//     boolean[] first = new boolean[20_000_001];
//
//     for (int i = 0; i < n; i++) {
//       first[readNumber() + 10_000_000] = true;
//     }
//
//     int m = readNumber();
//
//     byte[] result = new byte[m * 2];
//     int position = 0;
//     for (int i = 0; i < m; i++) {
//       result[position++] = (byte) (first[readNumber() + 10_000_000] ? '1' : '0');
//       result[position++] = ' ';
//     }
//     System.out.write(result, 0, position - 1);
//     System.out.flush();
//   }
// }

// // 개선 해결, 메모리 39308KB, 시간 250ms
// public class CardNumber {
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
//     boolean[] first = new boolean[20_000_001];
//
//     for (int i = 0; i < n; i++) {
//       first[readNumber() + 10_000_000] = true;
//     }
//
//     int m = readNumber();
//
//     StringBuilder stb = new StringBuilder();
//
//     for (int i = 0; i < m; i++) {
//       int num = readNumber() + 10_000_000;
//       if (first[num]) {stb.append("1 ");} else {stb.append("0 ");}
//     }
//
//     System.out.println(stb.deleteCharAt(stb.length() - 1));
//   }
// }

// 첫 해결, 메모리 134204KB, 시간 2565ms
// 불필요한 second 체크 배열, 결과 출력에 매번 print() flush 비용
// public class CardNumber {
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
//     boolean[] first = new boolean[20_000_001];
//     boolean[] second = new boolean[20_000_001];
//
//     for (int i = 0; i < n; i++) {
//       first[readNumber() + 10_000_000] = true;
//     }
//
//     int m = readNumber();
//
//     int[] secondArr = new int[m];
//
//     for (int i = 0; i < m; i++) {
//       int num = readNumber() + 10_000_000;
//       secondArr[i] = num;
//       second[num] = true;
//     }
//
//     for (int i = 0; i < m; i++) {
//       if (first[secondArr[i]] && second[secondArr[i]]) {System.out.print(1);} else {System.out.print(0);}
//       if (i != m - 1) {System.out.print(" ");}
//     }
//   }
// }
//
