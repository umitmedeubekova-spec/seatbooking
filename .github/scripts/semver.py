#!/usr/bin/env python3
"""Compute the next SeatBooking release from the latest source commit (ADR-006)."""

import os
import re
import subprocess
import sys
from pathlib import Path

RELEASE_TAG = re.compile(r"v(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)")
BREAKING_SUBJECT = re.compile(r"^[a-z]+(?:\([^)]+\))?!:")
FEATURE_SUBJECT = re.compile(r"^feat(?:\([^)]+\))?:")
TRAILER = re.compile(r"^(?:[\w-]+|BREAKING CHANGE)(?:: | #)")
BREAKING_TRAILER = re.compile(r"^BREAKING(?: |-)CHANGE: \S", re.MULTILINE)


def git(*args):
    return subprocess.check_output(["git", *args], text=True).strip()


def previous_release(commit):
    tags = [
        tag for tag in git("tag", "--merged", commit, "--list", "v*").splitlines()
        if RELEASE_TAG.fullmatch(tag)
    ]
    if not tags:
        return "v1.0.0"
    matches = [f"--match={tag}" for tag in tags]
    return git("describe", "--tags", "--abbrev=0", *matches, commit)


def change_type(subject, body):
    paragraphs = re.split(r"\n[ \t]*\n", body.strip())
    trailer_block = paragraphs[-1]
    if BREAKING_SUBJECT.match(subject) or (
        TRAILER.match(trailer_block) and BREAKING_TRAILER.search(trailer_block)
    ):
        return "MAJOR (breaking)"
    if FEATURE_SUBJECT.match(subject):
        return "MINOR (non-breaking)"
    return "PATCH (non-breaking)"


def main(ref):
    commit = git("rev-parse", "--verify", "--end-of-options", f"{ref}^{{commit}}")
    last_tag = previous_release(commit)
    subject = git("show", "-s", "--format=%s", commit)
    body = git("show", "-s", "--format=%b", commit)
    change = change_type(subject, body)
    major, minor, patch = map(int, RELEASE_TAG.fullmatch(last_tag).groups())

    if change.startswith("MAJOR"):
        major, minor, patch = major + 1, 0, 0
    elif change.startswith("MINOR"):
        minor, patch = minor + 1, 0
    else:
        patch += 1

    next_version = f"v{major}.{minor}.{patch}"
    summary = (
        "### SemVer (ADR-006)\n\n"
        f"- Source commit: `{commit}`\n"
        f"- Base version: **{last_tag}**\n"
        f"- Change type: **{change}**\n"
        f"- Next version: **{next_version}**\n"
    )
    print(summary, end="")
    for env, content in {
        "GITHUB_OUTPUT": f"next_version={next_version}\nchange_type={change}\n",
        "GITHUB_STEP_SUMMARY": summary,
    }.items():
        if env in os.environ:
            with Path(os.environ[env]).open("a", encoding="utf-8") as stream:
                stream.write(content)


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "HEAD")
