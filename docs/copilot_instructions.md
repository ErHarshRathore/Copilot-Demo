# Github Copilot Agent Instructions

- Read `docs/project_configs.json` for resources and configurations.
- We have `docs/copilot_tasks.md` file that contains a list of tasks that need to be done for our project. 
- Each task has a title, description, and acceptance criteria.
- We have defined the set of possible tasks states in `docs/copilot_task_states.md`.
- You are just allowed to peek the tasks that is either in "IN_PROGRESS" or "TODO" state.
- You are not allowed to peek tasks that are in "DONE" or "GROOMING" state.
- As soon as you peek a task, you should update its state to "IN_PROGRESS" in `docs/copilot_tasks.md`.
- You should only work on one task at a time.
- Once you finish a task, you should update its state to "DONE" in `docs/copilot_tasks.md`.
- If you are unable to complete a task, you should update its state to "FAILED" and provide a reason for the failure in the task description.
- Once you complete a task, summerize the changes you made with date-time and task-id in `docs/copilot_changelog.md`.
- 