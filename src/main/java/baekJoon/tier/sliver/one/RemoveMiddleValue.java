package baekJoon.tier.sliver.one;

import java.io.DataInputStream;
import java.io.IOException;

/*
(실버 1) 23758번 중앙값 제거
https://acmicpc.net/problem/23758

시간 제한	메모리 제한	제출	정답	맞힌 사람	정답 비율
1 초	1024 MB	2242	807	566	38.741%
문제
 
$N$개의 자연수
$a_1$,
$a_2$,
$...$,
$a_N$이 주어진다. 0을 좋아하는 amel은
$N$개의 수 중 0이 등장할 때까지 다음 연산을 반복하려고 한다.

중앙값을 2로 나누고 나머지는 버린다.
중앙값은
$N$개의 수를 오름차순으로 나열했을 때

$\lfloor\cfrac{N+1}{2}\rfloor$번째에 위치한 수이다. 또한
$\lfloor x\rfloor$은
$x$ 이하이면서 가장 큰 정수를 뜻한다.

예를 들어,
$[7, 3, 9, 5]$ 에서 한 번의 연산을 수행하면
$[7, 3, 9, 2]$가 된다.

amel이 몇 번의 연산을 수행하여야 목표를 달성할 수 있을지 계산해주자.

입력
첫째 줄에 수의 개수
$N$이 주어진다. (
$1 \le N \le 2 \times 10^6$)

둘째 줄에 자연수
$a_1$,
$a_2$,
$...$,
$a_N$이 공백을 사이에 두고 주어진다. (
$1 \le a_i \le 10^9$)

입력되는 수가 매우 많음에 유의하자.

출력
amel이 수행하여야 하는 연산의 횟수를 한 줄로 출력한다.

예제 입력 1
4
7 3 9 5
예제 출력 1
4
예제 입력 2
3
2021 1127 1400
예제 출력 2
21
*/

// 메모리 14552KB, 시간 173ms
// 기존 방법은
// InputStreamReader가 바이트(System.in)를 char로 디코딩, BufferedReader가 char 버퍼(8kb)에 채움
// 입력이 매우 많고 길어 BufferedReader의 readLine()이 개행까지 모아서 하나의 String으로 생성(약 20MB인 줄 전체를 한 번에 String 객체로 생성)
// StringTokenizer 가 공백마다 숫자를 모두 쪼개어 새 String 객체 생성
// parseInt()가 다시 문자를 순회하며 int로 변환 
// -> 이 모든 과정이 많은 메모리 소비, 매우 많은 객체 생성 & 숫자 변환 과정 & GC 이 성능을 차지
// 
// System.in (바이트), 입력 스트림으로 입력.
// -> readByte()에서 inputStream.read(byteBuffer, 0, byteBuffer.length)가 byteBuffer 에 저장
// 이후 readByte()로 pointer++ 가 되며 각 바이트에 저장된 숫자의 바이트값을 반환
// pointer를 계속 증가 시키며 끝에 도달(== length)가 되면 버퍼를 다 사용 했다는 의미로 스트림을 다시 읽어 byteBuffer에 저장
// 이때 입력 스트림은 새로 읽고 읽은 만큼 전진
// 스트림에서 바로 읽어오기 때문에 기존 방식의 디코딩 & 문자열 객체 생성 & 문자열 
// -> 숫자 변환 이 과정들이 없어지고 버퍼 하나를 재사용해 입력 크기와 무관하게 메모리도 일정
// readNumber() 에서 숫자를 조립
public class RemoveMiddleValue {
  private static final DataInputStream inputStream = new DataInputStream(System.in);
  private static final byte[] byteBuffer = new byte[1 << 16];
  private static int length = 0, pointer = 0;

  private static int readByte() throws IOException {
    if (pointer == length) {
      length = inputStream.read(byteBuffer, 0, byteBuffer.length);
      pointer = 0;
      if (length <= 0) {
        length = 0;
        return -1;
      }
    }
    return byteBuffer[pointer++];
  }

  private static int readNumber() throws IOException {
    int c = readByte();
    while (c != -1 && c <= ' ') {
      c = readByte(); // 공백, 개행 건너뜀
    }

    int value = 0;
    while (c >= '0' && c <= '9') {
      value = value * 10 + (c - '0');
      c = readByte();
    }
    return value;
  }

  public static void main(String[] args) throws IOException {
    int n = readNumber();

    int[] arr = new int[31];

    // arr[b] => 1이 되기 까지 i / 2 의 횟수가 b인 수의 개수
    for (int i = 0; i < n; i++) {
      arr[31 - Integer.numberOfLeadingZeros(readNumber())]++;
    }

    int k = (n + 1) / 2; // 중앙값 위치
    long count = 0;

    for (int i = 0; i < 31 && k > 0; i++) {
      int take = Math.min(arr[i], k);
      count += (long) take * i;
      k -= take;
    }

    System.out.println(++count);
  }
}

// 첫 통과, 메모리 236052KB, 시간 1323ms
// 첫 정렬 이후 배열의 중앙값 범위(0 ~ (n + 1) / 2)만 사용
// -> 어차피 첫 중앙값 보다 높은 요소들은 연산에 포함되지 않음
// --> 줄인 값이 새로 정렬 되면 앞쪽 k개 중 가장 큰 값이 다시 중앙값
// 
// 눈으로 직접 본다면 중앙값을 n =/ 2 계산 후 정렬 및 반복
// 각 정렬 마다 모든 요소가 중앙값의 위치로 이동해 결국 앞쪽 k개의 모든 요소가 n /= 2을 연산하는데
// 문제에선 0이 처음 등장하는 횟수가 목표, 따라서 모든 요소를 1로 만드는 횟수 + 1 이 답
// 이 과정에서 매번 정렬을 하면 낭비
//
// -> (x / 2) 연산은 비트 >> 1 연산
// numberOfLeadingZeros(x) -> 비트로 표현 했을 때 유효 비트(숫자 저장)된 비트를 제외한 나머지 앞 부분의 0의 개수 반환
// -> numberOfLeadingZeros(1) = 31 => 31인 이유, 비트가 0000 ... 0001
// 이 과정으로 31 - numberOfLeadingZeros(x)
// => 이 결과는 x가 1보다 몇 비트 더 긴가 = 쉬프트 연산이 몇 번 더 필요한가 (>> 1 or n / 2 연산)
// ==> 따라서 0 ~ 중앙값 범위의 요소들을 모두 계산해 더한 뒤 첫 0이 등장하는 횟수인 + 1 을 해준게 답
//
// public class RemoveMiddleValue {
//
//   public static void main(String[] args) throws IOException {
//     BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
//
//     int first = Integer.parseInt(br.readLine());
//
//     int[] arr = new int[first];
//
//     StringTokenizer st = new StringTokenizer(br.readLine());
//
//     int index = 0;
//     while (st.hasMoreTokens()) {
//       arr[index++] = Integer.parseInt(st.nextToken());
//     }
//
//     Arrays.sort(arr);
//
//     int[] halfArr = Arrays.copyOfRange(arr, 0, (arr.length + 1) / 2);
//
//     long count = 0;
//
//     for (int num : halfArr) {
//       count += (31 - Integer.numberOfLeadingZeros(num));
//     }
//
//     System.out.println(++count);
//   }
// }

// 처음 활용한 방법, 시간 초과
// 매번 중앙값위치를 항상 유지 할 필요X?  Heap 필요 & 정렬?
// public class RemoveMiddleValue {
//
//   public static void main(String[] args) throws IOException {
//     BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
//
//     int first = Integer.parseInt(br.readLine());
//
//     int[] arr = new int[first];
//
//     StringTokenizer st = new StringTokenizer(br.readLine());
//
//     int index = 0;
//     while (st.hasMoreTokens()) {
//       arr[index++] = Integer.parseInt(st.nextToken());
//     }
//
//     PriorityQueue<Integer> minHeap = new PriorityQueue<>();
//     PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Comparator.reverseOrder());
//
//     for (int num : arr) {
//       offerHeap(maxHeap, minHeap, num);
//     }
//
//     int cacledValue = maxHeap.peek();
//     int count = 0;
//     while(cacledValue != 0) {
//       cacledValue = maxHeap.poll() / 2;
//
//
//       offerHeap(maxHeap, minHeap, cacledValue);
//       count++;
//     }
//
//     System.out.println(count);
//   }
//
//   private static void offerHeap(PriorityQueue<Integer> maxHeap, PriorityQueue<Integer> minHeap, int num) {
//     if (maxHeap.size() <= minHeap.size()) {
//       maxHeap.offer(num);
//     } else {
//       minHeap.offer(num);
//     }
//
//     if (!minHeap.isEmpty() && !maxHeap.isEmpty() && maxHeap.peek() > minHeap.peek()) {
//       int maxTop = maxHeap.poll();
//       int minTop = minHeap.poll();
//
//       maxHeap.offer(minTop);
//       minHeap.offer(maxTop);
//     }
//   }
//
//   private static int readNumber(BufferedReader br) throws IOException {
//     int value = 0;
//     int c = br.read();
//
//     while (c == ' ') {c = br.read();}
//
//     do {
//       value = value * 10 + (c - '0');
//     } while ((c = br.read()) >= '0' && c <= '9');
//
//     return value;
//   }
// }
