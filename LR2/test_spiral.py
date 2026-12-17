from spiral import trajectory

def test_turns():
    assert list(trajectory()) == [(0, 0), (10, 0), (10, 15), (-10, 15),
                                  (-10, -10), (20, -10), (20, 25),
                                  (-20, 25), (-20, -20), (30, -20)]
    assert list(trajectory(0)) == [(0, 0)]

if __name__ == "__main__":
    test_turns()
