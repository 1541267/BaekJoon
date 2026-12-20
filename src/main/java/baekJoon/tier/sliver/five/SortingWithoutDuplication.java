package baekJoon.tier.sliver.five;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.StringTokenizer;

/*
(실버 5) 10867번 중복 빼고 정렬하기
https://acmicpc.net/problem/10867

시간 제한	메모리 제한	제출	정답	맞힌 사람	정답 비율
1 초	256 MB	26725	15636	13330	58.795%
문제
N개의 정수가 주어진다. 이때, N개의 정수를 오름차순으로 정렬하는 프로그램을 작성하시오. 같은 정수는 한 번만 출력한다.

입력
첫째 줄에 수의 개수 N (1 ≤ N ≤ 100,000)이 주어진다. 둘째에는 숫자가 주어진다. 이 수는 절댓값이 1,000보다 작거나 같은 정수이다.

출력
첫째 줄에 수를 오름차순으로 정렬한 결과를 출력한다. 이때, 같은 수는 한 번만 출력한다.

예제 입력 1
10
1 4 2 3 1 4 2 3 1 2
예제 출력 1
1 2 3 4
*/

// 메모리 23384KB, 시간 260ms
public class SortingWithoutDuplication {

  public static void main(String[] args) throws IOException {
    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
    BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(System.out));
    br.readLine();

    boolean[] check = new boolean[2001];

    StringTokenizer st = new StringTokenizer(br.readLine());

    while (st.hasMoreTokens()) {
      check[Integer.parseInt(st.nextToken()) + 1000] = true;
    }

    for (int i = 0; i < check.length; i++) {
      if (check[i]) {
        bw.write(i - 1000 + " ");
      }
    }

    bw.flush();
    bw.close();
  }
}
