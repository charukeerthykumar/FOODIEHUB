# Contributing to FoodieHub

Thank you for your interest in contributing to FoodieHub! Contributions, bug reports, suggestions, and improvements are welcome.

## Getting Started

Before contributing:

1. Read the project [README](README.md).
2. Review the [Code of Conduct](CODE_OF_CONDUCT.md).
3. Check existing issues and pull requests to avoid duplicate work.
4. Make sure you understand the project's existing architecture and technology stack.

## Technology Stack

FoodieHub V1 uses:

- Java 17
- Java Servlets 4.0
- JSP 2.3 and JSTL
- JDBC
- MySQL 8.4 with InnoDB
- Apache Maven
- Apache Tomcat 9

Please maintain compatibility with the existing V1 technology stack when contributing to the V1 branch.

## How to Contribute

### 1. Fork the Repository

Fork the FoodieHub repository to your GitHub account.

### 2. Clone Your Fork

```bash
git clone https://github.com/YOUR_USERNAME/FOODIEHUB.git
cd FOODIEHUB
```

### 3. Create a Branch

```bash
git checkout -b feature/your-feature-name
```

Use descriptive branch names, such as:

- `feature/improve-cart`
- `fix/login-validation`
- `docs/update-readme`

### 4. Make Your Changes

- Follow the existing project structure and coding style.
- Keep changes focused and understandable.
- Avoid introducing unnecessary dependencies.
- Do not commit database credentials or other sensitive information.
- Update documentation when your changes affect existing functionality.

### 5. Test Your Changes

Run the Maven build:

```bash
mvn clean test package
```

Verify the affected functionality locally before submitting your contribution.

### 6. Commit Your Changes

```bash
git add .
git commit -m "Describe your changes"
```

Use clear and meaningful commit messages.

### 7. Push Your Branch

```bash
git push origin feature/your-feature-name
```

### 8. Submit a Pull Request

Open a pull request against the FoodieHub repository's `main` branch.

Include:

- A clear description of the changes.
- The reason for the changes.
- Relevant screenshots, if applicable.
- Testing performed.
- Any related issue numbers.

## Reporting Bugs

If you find a bug, open a GitHub issue using the Bug Report template.

Include steps to reproduce the problem, expected behaviour, actual behaviour, and relevant screenshots or error messages.

## Suggesting Features

For new features or improvements, open an issue using the Feature Request template.

Explain the proposed functionality and why it would benefit FoodieHub.

## Security

Do not publish passwords, database credentials, API keys, or other sensitive information in issues or pull requests.

For security concerns, follow the instructions in [SECURITY.md](SECURITY.md).

## Commit Message Guidelines

Please use clear and descriptive commit messages.

Recommended format:

`<type>: <short description>`

Common types:

- `feat`: Add a new feature
- `fix`: Fix a bug
- `docs`: Documentation changes
- `refactor`: Code restructuring without changing functionality
- `test`: Add or update tests
- `chore`: Maintenance tasks

Examples:

- `docs: improve setup instructions`
- `fix: resolve cart quantity update issue`
- `test: add validation test cases`

Keep commit messages concise and explain what the change accomplishes.

## Questions and Discussions

For general questions, ideas, and project discussions, use the GitHub Discussions section when available.

Thank you for helping improve FoodieHub!
