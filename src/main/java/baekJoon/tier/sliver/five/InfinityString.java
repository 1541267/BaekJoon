package baekJoon.tier.sliver.five;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/*
(실버 5) 12871번 무한 문자열
https://acmicpc.net/problem/12871

시간 제한	메모리 제한	제출	정답	맞힌 사람	정답 비율
2 초	512 MB	7523	2817	2420	38.407%
문제
문자열 s가 있을 때, f(s)는 s를 무한번 붙인 문자열로 정의한다. 예를 들어, s = "abc" 인 경우에 f(s) = "abcabcabcabc..."가 된다.

다른 문자열 s와 t가 있을 때, f(s)와 f(t)가 같은 문자열인 경우가 있다. 예를 들어서, s = "abc", t = "abcabc"인 경우에 f(s)와 f(t)는 같은 문자열을 만든다.

s와 t가 주어졌을 때, f(s)와 f(t)가 같은 문자열을 만드는지 아닌지 구하는 프로그램을 작성하시오.

입력
첫째 줄에 s, 둘째 줄에 t가 주어진다. 두 문자열 s와 t의 길이는 50보다 작거나 같은 자연수이고, 알파벳 소문자로만 이루어져 있다.

출력
첫째 줄에 f(s)와 f(t)가 같으면 1을, 다르면 0을 출력한다.

예제 입력 1
ab
abab
예제 출력 1
1
예제 입력 2
abc
bca
예제 출력 2
0
*/

// 메모리 14696KB, 시간 99ms
// 50이하로 s, t 무한으로 늘렸을 때 s 로 만들 수 있는지 검사
// 길이가 길지는 않으나 직접 문자열을 늘려서 하기 보단 공통된 길이(최소 공배수)를 사용해 검사
// 인덱스는 charAt(i % 문자열 길이)를 순회
public class InfinityString {

  public static void main(String[] args) throws IOException {

    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

    String s = br.readLine();
    String t = br.readLine();

    int sLength = s.length();
    int tLength = t.length();

    int lcm = lcm(sLength, tLength);

    for (int i = 0; i < lcm; i++) {
      if (s.charAt(i % sLength) != t.charAt(i % tLength)) {
        System.out.println(0);
        return;
      }
    }

    System.out.println(1);
  }

  private static int lcm(int a, int b) {
    return (a / gcd(a, b)) * b;
  }

  private static int gcd(int a, int b) {
    if (b == 0) {return a;}
    return gcd(b, a % b);
  }
}
