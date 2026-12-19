import argparse
import json
import math
import re
import statistics
import time
import urllib.request
from pathlib import Path


BROKERS = ("rabbitmq", "kafka")
FILE_NAME = re.compile(r"[0-9a-f-]{36}_employees_(report|details)\.csv")
POLL_INTERVAL = 0.005


def measure(client, base_url, storage, broker, details, keep_files):
    endpoint = "/api/reports/employees" + ("/details" if details else "")
    started = time.perf_counter()
    with client.open(f"{base_url}{endpoint}?broker={broker}", timeout=15) as response:
        if response.status != 202:
            raise RuntimeError(f"{broker} returned HTTP {response.status}")
        report = json.load(response)
    confirmed = time.perf_counter()
    if report["broker"] != broker or report["status"] != "QUEUED":
        raise RuntimeError(f"Unexpected response for {broker}")

    name = report["fileName"]
    if not FILE_NAME.fullmatch(name):
        raise RuntimeError("Unexpected report filename")
    file = storage / name
    deadline = confirmed + 30
    while True:
        try:
            payload = file.read_bytes()
            break
        except (FileNotFoundError, PermissionError) as error:
            if time.perf_counter() >= deadline:
                raise RuntimeError(f"{broker}: report {name} was not readable within 30 seconds") from error
            time.sleep(POLL_INTERVAL)
    saved = time.perf_counter()
    if not keep_files:
        cleanup_deadline = saved + 2
        while True:
            try:
                file.unlink(missing_ok=True)
                break
            except PermissionError:
                if time.perf_counter() >= cleanup_deadline:
                    raise
                time.sleep(POLL_INTERVAL)
    return (confirmed - started) * 1000, (saved - started) * 1000, payload


def percentile95(samples):
    return sorted(samples)[math.ceil(len(samples) * 0.95) - 1]


def main():
    parser = argparse.ArgumentParser(description="Compare both brokers in the same Docker stack.")
    parser.add_argument("--url", default="http://127.0.0.1:8080")
    parser.add_argument("--storage", type=Path, default=Path("storage"))
    parser.add_argument("--samples", type=int, default=30, help="measured requests per broker")
    parser.add_argument("--warmup", type=int, default=5, help="discarded requests per broker")
    parser.add_argument("--details", action="store_true", help="measure the detailed CSV")
    parser.add_argument("--keep-files", action="store_true")
    args = parser.parse_args()
    if args.samples < 1 or args.warmup < 0:
        parser.error("--samples must be positive and --warmup cannot be negative")

    client = urllib.request.build_opener(urllib.request.ProxyHandler({}))
    measurements = {broker: ([], []) for broker in BROKERS}
    expected = None
    for pair in range(args.warmup + args.samples):
        order = BROKERS if pair % 2 == 0 else BROKERS[::-1]
        for broker in order:
            accepted, saved, payload = measure(
                client, args.url.rstrip("/"), args.storage, broker, args.details, args.keep_files
            )
            if expected is None:
                expected = payload
            if payload != expected:
                raise RuntimeError("The CSV changed during the benchmark. Keep the employee data stable.")
            if pair >= args.warmup:
                measurements[broker][0].append(accepted)
                measurements[broker][1].append(saved)

    print(f"{args.samples} requests per broker, {args.warmup} warm-ups, CSV {len(expected)} bytes")
    print("Broker     HTTP 202 median / p95 (ms)   CSV saved median / p95 (ms)")
    for broker, (accepted, saved) in measurements.items():
        print(f"{broker:10} {statistics.median(accepted):9.2f} / {percentile95(accepted):8.2f}"
              f"           {statistics.median(saved):9.2f} / {percentile95(saved):8.2f}")


if __name__ == "__main__":
    main()
