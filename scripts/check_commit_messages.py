import os
import re
import subprocess

allowed_types = "feat fix docs refactor test ci build chore perf style revert".split()
header_pattern = re.compile(r"(?P<type>[a-z]+)(?:\((?P<scope>[^()]+)\))?!?: \S.*")
commit_range = f"{os.environ['BASE_SHA']}..{os.environ['HEAD_SHA']}"

# Read the raw message so only its first line is checked.
log = subprocess.check_output(
    ["git", "log", "--no-merges", "--format=%h%x00%B", "-z", commit_range],
    encoding="utf-8",
    errors="replace",
)
fields = log.split("\0")[:-1]
invalid_commits = []
for sha, message in zip(fields[::2], fields[1::2], strict=True):
    header = header_pattern.fullmatch(message.partition("\n")[0])
    if not header or header["type"] not in allowed_types:
        invalid_commits.append(sha)
        continue
    scope = header["scope"]
    if scope is not None and not scope.strip():
        invalid_commits.append(sha)

if invalid_commits:
    for sha in invalid_commits:
        print(f"::error::Invalid commit header in {sha}")
    print("Expected: type(scope)!: description (scope and ! are optional)")
    print(f"Allowed types: {', '.join(allowed_types)}")
    raise SystemExit(1)

print(f"Validated {len(fields) // 2} commit header(s).")
