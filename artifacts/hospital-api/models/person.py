# =====================================================
# OOP CONCEPT: BASE CLASS (Abstraction + Encapsulation)
# =====================================================
# Person is the base class. Doctor, Nurse, and Patient
# all share common info like name, age, and phone.
# We put shared stuff here so we don't repeat ourselves.

class Person:
    """Base class for all people in the hospital system."""

    def __init__(self, name: str, age: int, phone: str):
        # Private attributes (encapsulation)
        self._name = name
        self._age = age
        self._phone = phone

    # GETTERS (accessing private data safely)
    def get_name(self) -> str:
        return self._name

    def get_age(self) -> int:
        return self._age

    def get_phone(self) -> str:
        return self._phone

    # SETTERS
    def set_name(self, name: str):
        self._name = name

    def set_age(self, age: int):
        self._age = age

    def set_phone(self, phone: str):
        self._phone = phone

    # This method can be OVERRIDDEN by child classes (Polymorphism)
    def get_info(self) -> dict:
        return {
            "name": self._name,
            "age": self._age,
            "phone": self._phone
        }
