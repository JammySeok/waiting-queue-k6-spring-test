// 2단계: 대기열 없이 /enter를 직접 호출 (대기열 적용 전 기준값 측정)
import http from "k6/http";
import { check } from "k6";

const BASE_URL = __ENV.BASE_URL || "http://localhost:8080";

export const options = {
    scenarios: {
        open_run: {
            executor: "ramping-arrival-rate",  // 초당 요청 수를 단계별로 변경
            startRate: 10,  // 시작 시 초당 요청 수
            timeUnit: "1s",  // rate의 기준 시간
            preAllocatedVUs: 100,  // 미리 준비해 둘 VU 수
            maxVUs: 500,  // 응답 대기 중인 요청이 최대 500개 -> 처리 한계 초당 50 기준 최대 약 10초 대기
            stages: [
                { target: 30, duration: "10s" },  // 10초 동안 초당 30까지 (한계 아래)
                { target: 100, duration: "10s" },  // 10초 동안 초당 100까지 (한계 2배, 오픈런)
                { target: 100, duration: "20s" },  // 초당 100 유지
            ],
        },
    },
    // 테스트 합격 기준
    thresholds: {
        http_req_failed: ["rate<0.01"],
        http_req_duration: ["p(95)<1000"],  // 사용자가 기다릴 수 있는 한계를 1초로 가정
    },
};

export default function () {
    const res = http.post(`${BASE_URL}/enter/direct`);

    check(res, {
        "status is 200": (r) => r.status === 200,
    });
}