# Bring in factory commit 971434558433, which is not a release (#162)

Bring the factory in `.factory` up to commit 971434558433, which is not a release, which is commit 9714345584332e35de4d3eb9a259d0ce54284f86 of https://github.com/dpeckham/factory, and keep what this project changed in it.

    What is new:
    - Load the dashboard much faster

## The factory said

The dashboard should now load much faster, though I didn't time the speed-up against the old version. It still judges whether a number got worse by comparing it with a week earlier, not with the last release as the newer factory does, because that was your project's choice and it catches slow growth.

It is built. It goes into `main` once it has passed the checks.

---

The pull request for it:

# Bring in factory commit 971434558433, which is not a release (#163)

The dashboard should now load much faster, though I didn't time the speed-up against the old version. It still judges whether a number got worse by comparing it with a week earlier, not with the last release as the newer factory does, because that was your project's choice and it catches slow growth.

Closes #162.