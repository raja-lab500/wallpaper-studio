# Security Policy

## Supported versions

Only the latest release receives security fixes.

| Version | Supported |
| ------- | --------- |
| 1.1.x   | Yes       |
| 1.0.x   | No        |

## Reporting a vulnerability

Please do not report security problems in a public issue.

Contact the maintainer privately through GitHub (@raja-lab500).

Please include:

- What the problem is and where it is in the code
- Steps to reproduce it
- The app version and Android version you tested on

You can expect an acknowledgement within a reasonable time. Fixes are released as new versions, and credit is given to the reporter if they wish.

## Scope notes

- The Pexels API key is kept only in the app's private settings on the phone. It is sent only in the request header to `api.pexels.com`.
- The app contacts only `api.pexels.com` and `images.pexels.com`.
- Recipe wallpapers, favourites and saved pictures stay on the device.
