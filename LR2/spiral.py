"""Прямоугольная спираль. Вариант 4."""
def trajectory(turns=9, start=10, increment=5):
    """Точки поворота, начиная с исходной позиции."""
    x = y = 0
    yield x, y
    directions = ((1, 0), (0, 1), (-1, 0), (0, -1))
    for i in range(turns):
        dx, dy = directions[i % 4]
        length = start + i * increment
        x += dx * length
        y += dy * length
        yield x, y


def draw():
    import turtle
    turtle.speed(0)
    turtle.pensize(2)
    for x, y in list(trajectory())[1:]:
        turtle.goto(x, y)
        turtle.left(90)
    turtle.done()


if __name__ == "__main__":
    draw()
