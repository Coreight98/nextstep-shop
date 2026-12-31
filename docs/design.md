# 설계 메모

레거시 주문 리팩터링(2단계), 정률 쿠폰·버그 픽스(3단계), 포인트(4단계)를 거친 뒤의 모습이다.

## 패키지와 책임

| 패키지 | 아는 것 |
|---|---|
| `member` | 회원, 등급별 할인율·적립률·배송비 면제, 보유 포인트 |
| `product` | 상품 가격, 재고 |
| `coupon` | 쿠폰 종류와 종류별 할인 방식 |
| `order` | 주문 항목 묶음, 금액 조립, 배송비·일요일·포인트 사용 규칙 |
| `common` | 비즈니스 규칙 위반 예외와 응답 변환 |

## 의존 방향

실제 `import` 를 훑어 그린 것이다.

```
order.application ──▶ member.infra, product.infra, coupon.infra, order.domain, order.infra
order.domain      ──▶ member.domain, product.domain
order.ui          ──▶ order.application, order.domain
coupon.domain     ──▶ member.domain, order.domain      ← 역방향
```

`order` 가 나머지를 쓰는 것이 기본 방향인데, **`coupon.domain` 만 `order.domain` 을 되쓴다.**
이 방향은 `ArchitectureTest` 가 지킨다. 다른 모듈이 `order` 를 되쓰면 테스트가 깨진다.
`CouponType.applyTo` 가 `OrderAmount` 를 받아 할인된 `OrderAmount` 를 돌려주기 때문이다.

패키지 단위로는 순환이 아니다. `order.domain` 은 `coupon` 을 모른다.
모듈 단위로 보면 `order ↔ coupon` 이 서로를 안다.

## 알면서 둔 것

### 1. 쿠폰이 주문 금액을 안다

쿠폰이 할인을 직접 적용하려면 깎을 대상을 알아야 한다. 대안은 쿠폰이 할인 금액만
돌려주고 주문이 적용하는 것인데, 그러면 무료 배송 쿠폰을 같은 방식으로 표현할 수 없다.
금액을 깎지 않고 배송비 면제 여부만 바꾸기 때문이다. 네 종류를 한 메서드로 다루려고
`OrderAmount` 를 주고받기로 했다.

### 2. `CouponType` 이 77줄이다

`docs/domain-rule.md` 의 클래스 50줄 기준을 넘는 유일한 파일이다.
그중 24줄이 "종류별로 어느 할인 값을 쓰는가" 표다.

```
                amount  rate  limit
FIXED_AMOUNT      O      X      X
RATE              X      O      X
RATE_WITH_LIMIT   X      O      O
FREE_SHIPPING     X      X      X
```

쿠폰 종류를 엔티티 상속으로 나누면 이 표가 사라진다. 각 하위 클래스가 자기 필드만
가지므로 잘못된 조합을 표현할 수 없다. 대신 종류를 추가할 때 고칠 곳이
엔티티·enum·팩토리 셋으로 늘고, 종류 표현이 enum 과 클래스로 두 벌이 된다.
종류별 차이가 `int` 세 개뿐인 지금은 enum 을 유지했다.
필드 구조가 종류마다 갈라지기 시작하면 그때 나눈다.

규칙을 코드에 맞춰 고치지 않고 초과를 그대로 뒀다.

### 3. `Order` 객체가 없다

주문 한 건을 나타내는 것이 `OrderService.order()` 메서드뿐이다.
회원·항목·쿠폰을 모두 가진 객체가 없어서 금액 조립을 서비스가 한다.
주문을 저장하는 요구사항이 없어 만들지 않았다.

### 4. `OrderAmount` 가 필드 넷이다

```java
productTotal   무료 배송 쿠폰의 1만원 기준
payment        지금까지 계산된 결제 금액
freeShipping   쿠폰으로 면제됐는지 (배송비를 붙이기 전에 필요하다)
shippingFee    얼마가 붙었는지 (적립 대상 = 결제 금액 - 배송비)
```

4단계에서 `shippingFee` 가 늘었다. 적립 대상이 "결제 금액에서 배송비를 뺀 금액"이라
붙인 금액을 기억해야 한다. 전에는 `payment` 에 더하고 잊었다.

`freeShipping` 과 `shippingFee` 를 `Shipping` 값 객체로 묶는 것을 검토했다.
필드는 셋으로 줄지만 클래스가 하나 늘고 읽는 사람이 파일을 하나 더 열어야 한다.
네 필드 모두 쓰이는 이유가 분명해서 그대로 뒀다.

### 5. `Grade` 생성자가 위치 인자 셋이다

`GOLD(0.95, false, 2)` 에서 `2` 가 적립률인지 알기 어렵다.
할인율을 퍼센트로 통일하면 읽히지만 버림 위치가 달라져 결과가 1원씩 어긋난다.
(`(int)(10005 * 0.9) = 9004` vs `10005 - 10005 * 10 / 100 = 9005`)
자바에는 named parameter 가 없어 주석 외에 방법을 찾지 못했다.

### 6. 상품 조회를 람다로 넘긴다

```java
new OrderLines(productIds, quantities, productRepository::findById)
```

일급 컬렉션에 컬렉션 외의 필드를 두지 않으려고 리포지토리를 만들 때만 받아 쓰고 버린다.
생성 책임을 서비스에 두는 편이 나을 수도 있다.
