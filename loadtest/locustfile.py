"""
Single-user Locust script (하드코딩)
한 클래스(SingleUser)에서 동시에:
 - 세션 로그인 폭격 (auth-session)
 - 고정 JSESSIONID로 /order (세션 주문; auth-session 마비 시 실패 기대)
 - JWT 로그인 폭격 (auth-jwt)
 - 고정 JWT로 /order (JWT 주문; auth-jwt 마비여도 성공 기대)

UI에서 이 하나만 선택해서 실행하면 됩니다.
"""

import os
import random
from locust import HttpUser, task, between, events

# ---- 서버 엔드포인트 (필요시 환경변수로 덮어쓰기 가능) ----
AUTH_SESSION_BASE = os.getenv("AUTH_SESSION_BASE", "http://localhost:8081")
AUTH_JWT_BASE     = os.getenv("AUTH_JWT_BASE",     "http://localhost:8082")
PRODUCT_BASE      = os.getenv("PRODUCT_BASE",      "http://localhost:8083")
ORDER_BASE        = os.getenv("ORDER_BASE",        "http://localhost:8084")

# ---- 하드코딩 자격 정보 (요청하신 값들) ----
DEFAULT_USERNAME = "a"
DEFAULT_PASSWORD = "1"
FIXED_SESSION_ID = "085BA617E8DC5F07B2D328A470BF6358"
FIXED_JWT_TOKEN  = ("eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhIiwiaXNzIjoiYXV0aC1qd3QtZGVtbyIsImF1ZCI6ImRkb3MtbGFiIiwiaWF0IjoxNzU5MDU4NTMyLCJleHAiOjE3NTkwNjIxMzIsInVpZCI6MX0.kNJx6ZfFhrrTSDckHT-yaqpO4TTdMngLwrN_6Bwkst4")

# ---- 실험 파라미터 (환경변수로 오버라이드 가능) ----
TARGET_PRODUCT_ID = int(os.getenv("TARGET_PRODUCT_ID", "1"))
ORDER_QTY_MIN = int(os.getenv("ORDER_QTY_MIN", "1"))
ORDER_QTY_MAX = int(os.getenv("ORDER_QTY_MAX", "3"))
ORDER_REQ_TIMEOUT = float(os.getenv("ORDER_REQ_TIMEOUT", "5.0"))  # seconds

# 가중치: 같은 사용자 내에서 어떤 작업이 더 자주 실행될지 조절
W_SESSION_ATTACK = int(os.getenv("W_SESSION_ATTACK", "4"))
W_SESSION_ORDER  = int(os.getenv("W_SESSION_ORDER", "3"))
W_JWT_ATTACK     = int(os.getenv("W_JWT_ATTACK", "4"))
W_JWT_ORDER      = int(os.getenv("W_JWT_ORDER", "3"))


# ---------- 공통 요청 유틸 ----------
def session_login(client, username=DEFAULT_USERNAME, password=DEFAULT_PASSWORD):
    with client.post(
        f"{AUTH_SESSION_BASE}/auth/login",
        json={"username": username, "password": password},
        name="auth-session:POST /auth/login",
        catch_response=True,
    ) as res:
        if res.status_code != 200:
            res.failure(f"Session login failed: {res.status_code} {res.text}")
            return None
        return res  # 쿠키는 client가 보관(하지만 여기선 고정 JSESSIONID 사용)

def jwt_login(client, username=DEFAULT_USERNAME, password=DEFAULT_PASSWORD):
    with client.post(
        f"{AUTH_JWT_BASE}/auth/login",
        json={"username": username, "password": password},
        name="auth-jwt:POST /auth/login",
        catch_response=True,
    ) as res:
        if res.status_code != 200:
            res.failure(f"JWT login failed: {res.status_code} {res.text}")
            return None
        try:
            token = res.json()["data"]["token"]
            return token
        except Exception as e:
            res.failure(f"JWT parse error: {e}")
            return None

def order_with_session_cookie(client, jsessionid, product_id, qty):
    headers = {"Cookie": f"JSESSIONID={jsessionid}"}
    with client.post(
        f"{ORDER_BASE}/order",
        json={"productId": product_id, "qty": qty},
        headers=headers,
        name="order:POST /order (SESSION cookie)",
        catch_response=True,
        timeout=ORDER_REQ_TIMEOUT,
    ) as res:
        if res.status_code not in (200, 201):
            res.failure(f"Session-order failed: {res.status_code} {res.text}")

def order_with_jwt(client, token, product_id, qty):
    headers = {"Authorization": f"Bearer {token}"}
    with client.post(
        f"{ORDER_BASE}/order",
        json={"productId": product_id, "qty": qty},
        headers=headers,
        name="order:POST /order (JWT)",
        catch_response=True,
        timeout=ORDER_REQ_TIMEOUT,
    ) as res:
        if res.status_code not in (200, 201):
            res.failure(f"JWT-order failed: {res.status_code} {res.text}")


# ---------- Single combined user ----------
class SingleUser(HttpUser):
    """
    하나의 사용자 클래스에서 동시에:
     - 세션 로그인 폭격 (session_login)
     - 고정 세션으로 주문 (order_with_session_cookie)
     - jwt 로그인 폭격 (jwt_login)
     - 고정 jwt로 주문 (order_with_jwt)

    UI에서 이 클래스 하나만 선택해 실행하세요.
    """
    wait_time = between(0.1, 0.6)
    host = "http://dummy"  # Locust 규칙
    # 추상 아님 — UI에 표시됩니다

    def on_start(self):
        # 미리 받은 고정 값들 사용
        self.jsid = FIXED_SESSION_ID
        self.fixed_token = FIXED_JWT_TOKEN
        # token 갱신을 섞고 싶으면 주기적으로 jwt_login을 호출하는 태스크가 있음
        self.token = self.fixed_token

    # 세션 로그인 공격 (빈번하게 실행)
    @task(W_SESSION_ATTACK)
    def do_session_attack(self):
        session_login(self.client, DEFAULT_USERNAME, DEFAULT_PASSWORD)

    # 세션으로 주문 (고정 JSESSIONID 사용)
    @task(W_SESSION_ORDER)
    def do_session_order(self):
        qty = random.randint(ORDER_QTY_MIN, ORDER_QTY_MAX)
        order_with_session_cookie(self.client, self.jsid, TARGET_PRODUCT_ID, qty)

    # JWT 로그인 공격 (토큰 발급 폭격)
    @task(W_JWT_ATTACK)
    def do_jwt_attack(self):
        # 이 태스크는 실제 로그인 요청을 보냅니다 (서버 과부하 유도)
        t = jwt_login(self.client, DEFAULT_USERNAME, DEFAULT_PASSWORD)
        if t:
            # 로그인 폭격 중에도 로컬 token은 유지(필요 시 덮어쓰기)
            self.token = t

    # JWT로 주문 (고정 토큰 또는 최신 발급 토큰 사용)
    @task(W_JWT_ORDER)
    def do_jwt_order(self):
        qty = random.randint(ORDER_QTY_MIN, ORDER_QTY_MAX)
        # 우선 최신 발급 토큰(self.token) 사용, 없으면 미리 고정된 토큰 사용
        token = getattr(self, "token", None) or self.fixed_token
        order_with_jwt(self.client, token, TARGET_PRODUCT_ID, qty)


# ---------- 이벤트 훅 ----------
@events.test_start.add_listener
def on_test_start(environment, **kwargs):
    print("[Locust] Test started. Targets:",
          AUTH_SESSION_BASE, AUTH_JWT_BASE, PRODUCT_BASE, ORDER_BASE)

@events.test_stop.add_listener
def on_test_stop(environment, **kwargs):
    print("[Locust] Test finished.")
