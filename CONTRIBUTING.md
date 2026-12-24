# Contributing to OK-Means

Thank you for your interest in contributing to OK-Means! This document provides guidelines for contributing to the project.

## How to Contribute

### Reporting Bugs
- Use the issue tracker to report bugs
- Describe the problem in detail
- Include steps to reproduce the issue
- Provide information about your environment (OS, Java version, etc.)

### Suggesting Enhancements
- Use the issue tracker for enhancement suggestions
- Clearly describe the enhancement and its benefits
- Consider the impact on existing functionality

### Pull Requests
1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -am 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Create a pull request

## Development Setup

1. Clone the repository
2. Install Java 11 or higher and Apache Maven
3. Build and verify tests with `mvn test`
4. Package the application with `mvn package`

## Code Style

- Follow Java naming conventions
- Use meaningful variable and method names
- Comment complex algorithms and business logic
- Maintain consistency with existing code style
- Write unit tests for new functionality

## Project Structure

- `src/main/java/ok/means/` - Core clustering algorithms
- `src/main/java/Halaman/` - GUI components
- `src/main/java/Penyimpanan/` - Data storage and transfer classes
- `src/test/java/ok/means/` - JUnit 4 unit and integration tests
- `pom.xml` - Maven build and dependency configuration

## Testing

- Run `mvn test` to execute the unit and integration test suite
- Ensure existing functionality remains intact
- Add new tests for new features

## Questions?

If you have questions, feel free to open an issue or contact the maintainers.