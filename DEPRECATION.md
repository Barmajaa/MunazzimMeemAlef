# Deprecation Policy

## Current status

No user-facing feature or public API has been announced as deprecated in the current repository. The `1.0.0` Windows release remains unpublished; automated checks and portable image generation passed, but a startup smoke test of the portable launcher and publishing remain outstanding as recorded in the [roadmap](ROADMAP.md). This policy does not announce a removal or support timeline.

## How deprecations will be handled

When maintainers decide that a user-facing capability, data format, or supported integration should be retired, the project should:

1. Explain the reason, affected versions, and expected impact in a public issue or pull request.
2. Document the deprecation and available alternative in this file and the [changelog](CHANGELOG.md), clearly separating a proposal from an accepted decision.
3. Provide a migration path when stored user data or workflows are affected, and test that path before release.
4. State any removal version or date only after maintainers have approved it; do not promise a timeline before one is decided.
5. Remove or revise the notice when the decision is superseded, preserving the history in the changelog or release notes.

Security, legal, or technical constraints may require a shorter transition; any such exception should be explained publicly when it is safe to do so.