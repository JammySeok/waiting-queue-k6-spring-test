import http from "k6/http";
import { check } from "k6";

const BASE_URL = __ENV.BASE_URL || "http://localhost:8080";

export const options = {
    vus: 10,  // 동시에 실행되는 가상 사용자 수
    duration: "10s",  // 테스트 시간
    // 테스트 합격 기준
    thresholds: {
        http_req_failed: ["rate<0.01"],
        http_req_duration: ["p(95)<200"],
    },
};

// sleep 없이 응답을 받자마자 다음 요청 (closed model 최대 처리량 측정)
export default function () {
    const res = http.get(`${BASE_URL}/ping`);

    check(res, {
        "status is 200": (r) => r.status === 200,
    });
}