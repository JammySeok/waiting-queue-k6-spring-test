// 1단계: open model (응답 속도와 상관없이 초당 100개로 고정)
import http from "k6/http";
import { check } from "k6";

const BASE_URL = __ENV.BASE_URL || "http://localhost:8080";

export const options = {
    scenarios: {
        constant_rps: {
            executor: "constant-arrival-rate",  // 응답 속도와 상관없이 일정한 속도로 요청 시작
            rate: 100,  // timeUnit마다 시작할 반복(요청) 수
            timeUnit: "1s",  // rate의 기준 시간 -> 초당 100번
            duration: "10s",  // 테스트 시간
            preAllocatedVUs: 50,  // 미리 준비해 둘 VU 수
            maxVUs: 200,  // 놀고 있는 VU가 없으면 이 수까지 늘림 (넘으면 dropped_iterations)
        },
    },
    // 테스트 합격 기준
    thresholds: {
        http_req_failed: ["rate<0.01"],
        http_req_duration: ["p(95)<200"],
    },
};

export default function () {
    const res = http.get(`${BASE_URL}/ping`);

    check(res, {
        "status is 200": (r) => r.status === 200,
    });
}