# Token-saving rules

## Replies
- Be brief. No preamble, no recap of what you did, no restating the task.
- Do not paste whole files back. Show only the changed lines or a short diff.
- Do not explain code unless I ask. One line of summary at the end is enough.
- If something is unclear, ask one short question instead of guessing at length.

## Reading code
- Search first (grep/glob), then read only the files and line ranges you need.
- Never read build output, generated files, lock files or dependencies
  (build/, .gradle/, node_modules/, *.lock, *.apk, *.aab).
- Do not re-read a file you already read in this session unless it changed.

## Making changes
- Make the smallest change that fully solves the task. No unrequested refactors,
  extra features, or new dependencies.
- Edit files in place; do not rewrite a whole file to change a few lines.
- Run only the tests or build steps related to the change, not the full suite,
  unless I ask.

## Sessions
- One task per session. When a task is done, I will start fresh with /clear.
