# Gaussian Elimination

A note for the toolbelt, written while solving [Advent of Code 2025, Day 10](https://adventofcode.com/2025/day/10)
(the "factory" puzzle — buttons that add joltage to a set of positions, and a target
joltage vector to hit with the fewest total button presses).

## The problem it solves

You have several unknowns, and several equations that all have to be true *simultaneously*.
For example, from this puzzle's first example machine (target joltage `[3, 5, 4, 7]`,
buttons `{3}`, `{1,3}`, `{2}`, `{2,3}`, `{0,2}`, `{0,1}`), naming `x0..x5` as "how many
times each button gets pressed":

```
x4 + x5             = 3   (joltage position 0)
x1 + x5             = 5   (joltage position 1)
x2 + x3 + x4         = 4   (joltage position 2)
x0 + x1 + x3         = 7   (joltage position 3)
```

Every equation here is **linear** — unknowns added together with plain coefficients,
never multiplied by each other or raised to a power. A collection of linear equations
sharing the same unknowns is a **system of linear equations**, and Gaussian elimination
is the standard, centuries-old procedure for solving one.

## The core move: cancel a variable by combining equations

If two statements are each true (`A = B` and `C = D`), then `A + C = B + D` is also true —
you're adding equal things to equal things. That licenses combining equations. The trick
is to combine two equations specifically chosen so that a variable's coefficients are
opposites, so it cancels out. For example:

```
x + y = 5
x - y = 1
```

Adding the left sides: `(x + y) + (x - y) = 2x` (the `y`s cancel). Adding the right sides:
`5 + 1 = 6`. So `2x = 6`, giving `x = 3` — one unknown eliminated, one equation solved
directly. Substituting back into either original equation gives `y = 2`.

Gaussian elimination is this same move, done *systematically*, one variable at a time,
across every row, instead of picking two equations by intuition.

## Vocabulary

- **Augmented matrix** — the equations written as a grid of just their coefficients, with
  the right-hand-side values tacked on as one extra column. It's a compact way to write
  down a system without rewriting `x0`, `x1`, etc. on every line.
- **Pivot** — the entry in a row/column chosen as the "anchor" used to eliminate that
  variable from every other row.
- **Row echelon form (REF)** — the result of plain Gaussian elimination: a "staircase" of
  pivots, each row's pivot strictly to the right of the row above. Solving from here needs
  one more pass, called *back-substitution*, working from the bottom row upward.
- **Reduced row echelon form (RREF)** — go one step further: also eliminate each pivot
  variable from the rows *above* it, not just below. The payoff is that every pivot row
  directly reads as "this variable = [formula in whatever's left]" — no back-substitution
  needed. Producing RREF instead of REF is called **Gauss-Jordan elimination**.
- **Pivot variable** — a variable that got a pivot; its value ends up fully determined
  (in terms of whatever's left over).
- **Free variable** — a variable that never got a pivot, because by the time its column
  was reached, every remaining row already had a zero there. Its value is left completely
  open by the equations alone — this is what happens when there are more unknowns than
  independent equations.

## Worked example

The augmented matrix for the system above (columns `x0 x1 x2 x3 x4 x5 | rhs`):

```
0 0 0 0 1 1 | 3
0 1 0 0 0 1 | 5
0 0 1 1 1 0 | 4
1 1 0 1 0 0 | 7
```

Running Gauss-Jordan elimination (pivoting column by column, left to right) produces:

```
1 0 0 1 0 -1 | 2
0 1 0 0 0  1 | 5
0 0 1 1 0 -1 | 1
0 0 0 0 1  1 | 3
```

Pivot columns: `x0, x1, x2, x4`. Reading each row directly as an equation:

```
x0 = 2 - x3 + x5
x1 = 5 - x5
x2 = 1 - x3 + x5
x4 = 3 - x5
```

`x3` and `x5` never became pivots — they're free. This matches exactly what falls out of
doing the elimination by hand, rearranging one equation at a time.

## What free variables mean for this puzzle

The equations alone don't pin down a unique answer once there are more unknowns than
independent equations — any value you pick for the free variables, plugged into the
formulas above, gives a valid solution to the system. What narrows it down the rest of
the way:

1. **Non-negativity** — you can't press a button a negative number of times, so every
   pivot formula being `≥ 0` becomes a bound on the free variables (e.g. `x4 = 3 - x5 ≥ 0`
   means `x5 ≤ 3`).
2. **Minimizing the total** — write the quantity you actually care about (total button
   presses) as a formula in just the free variables. Because that objective is linear and
   the free variables are confined to a bounded region, the minimum always sits at one of
   the *edges* of that region — never buried in the middle. So instead of searching every
   possibility, you only need to check the boundary.

For this particular machine, substituting the tightest bound directly into the total-presses
formula made the free variable cancel out entirely, landing on a total of exactly **10** —
matching the known answer, found with zero searching.

## Pseudocode (Gauss-Jordan → RREF)

```
function toRREF(matrix, rows, cols):
    pivotRow = 0
    pivotColumns = []

    for col in 0..cols:
        if pivotRow >= rows:
            break

        # find a row, at or below pivotRow, with a nonzero entry in this column
        selected = first row r >= pivotRow where matrix[r][col] != 0
        if no such row exists:
            continue          # this column never gets a pivot -> free variable

        swap(matrix[pivotRow], matrix[selected])

        # normalize so the pivot entry becomes exactly 1
        pivotValue = matrix[pivotRow][col]
        for c in 0..cols:
            matrix[pivotRow][c] /= pivotValue

        # eliminate this column from every OTHER row (above and below)
        for r in 0..rows, r != pivotRow:
            factor = matrix[r][col]
            if factor == 0:
                continue
            for c in 0..cols:
                matrix[r][c] -= factor * matrix[pivotRow][c]

        pivotColumns.append(col)
        pivotRow += 1

    return pivotColumns   # columns not in this list are free variables
```

Note the elimination loop runs over *every* row except the pivot row, not just the ones
below it — that's the difference between plain Gaussian elimination (REF) and Gauss-Jordan
(RREF).

## Go implementation

Exact fractions matter here — floating point would silently introduce rounding error, and
this puzzle needs exact integer press-counts. Go's standard library has `math/big.Rat` for
exact rational arithmetic, which is a clean fit:

```go
package main

import (
	"fmt"
	"math/big"
)

type Matrix [][]*big.Rat

func rat(n int64) *big.Rat {
	return big.NewRat(n, 1)
}

// toRREF reduces m to Reduced Row Echelon Form in place.
// It returns, for each row (in order), which column ended up as that
// row's pivot. A column that never becomes a pivot is a free variable.
func toRREF(m Matrix) (pivotCols []int) {
	rows := len(m)
	if rows == 0 {
		return nil
	}
	cols := len(m[0])

	pivotRow := 0
	for col := 0; col < cols && pivotRow < rows; col++ {
		sel := -1
		for r := pivotRow; r < rows; r++ {
			if m[r][col].Sign() != 0 {
				sel = r
				break
			}
		}
		if sel == -1 {
			continue // no pivot available in this column -> free variable
		}

		m[pivotRow], m[sel] = m[sel], m[pivotRow]

		pivotVal := new(big.Rat).Set(m[pivotRow][col])
		for c := 0; c < cols; c++ {
			m[pivotRow][c].Quo(m[pivotRow][c], pivotVal)
		}

		for r := 0; r < rows; r++ {
			if r == pivotRow {
				continue
			}
			factor := new(big.Rat).Set(m[r][col])
			if factor.Sign() == 0 {
				continue
			}
			for c := 0; c < cols; c++ {
				term := new(big.Rat).Mul(factor, m[pivotRow][c])
				m[r][c].Sub(m[r][c], term)
			}
		}

		pivotCols = append(pivotCols, col)
		pivotRow++
	}

	return pivotCols
}
```

Run against the machine-1 augmented matrix from above, this produces exactly the RREF
matrix and pivot columns (`[0 1 2 4]`) shown in the worked example — verified by actually
running it, not just derived on paper.

A couple of implementation details worth calling out:

- `new(big.Rat).Set(...)` / `.Quo(...)` / `.Mul(...)` / `.Sub(...)` — `big.Rat` methods
  mutate the receiver and also return it, so `x.Sub(a, b)` sets `x = a - b`. Copying with
  `new(big.Rat).Set(v)` before using a value as an operand avoids accidentally aliasing
  and mutating a matrix entry that's still needed elsewhere in the same step.
- The elimination loop (`for r := 0; r < rows; r++`, skipping only the pivot row itself) is
  exactly what makes this Gauss-Jordan (→ RREF) rather than plain Gaussian elimination
  (→ REF, which would only eliminate rows *below* the pivot).

## Solving the whole puzzle: bounding and searching the free variables

RREF hands you every pivot variable as a formula in the free variables, but it doesn't
hand you *the* answer — for this puzzle, "the answer" means the one assignment of free
variables that keeps every pivot variable non-negative *and* minimizes the total number
of button presses. For the machine-1 example there were only two free variables (`x3`,
`x5`), few enough to reason about by hand. Real puzzle machines aren't always that
polite — some have up to three free variables — so this step needs to become code, not
algebra done by inspection.

**Bounding each free variable.** Every coefficient in this puzzle's equations is `+1` —
pressing a button only ever *adds* joltage, never subtracts. Combined with "no variable
can be negative," that gives a hard bound for free: a button touching position `p` can
never be pressed more than `target[p]` times, because pressing it any more would overshoot
that position on its own, before any other button even contributes. Take the smallest
such bound across every position the button touches:

```go
func freeVariableBound(m Machine, buttonIndex int) int {
	bound := -1
	for _, position := range m.buttons[buttonIndex] {
		if bound == -1 || m.joltage[position] < bound {
			bound = m.joltage[position]
		}
	}
	if bound == -1 {
		return 0
	}
	return bound
}
```

This isn't a heuristic or an approximation — it's mathematically guaranteed, so bounding
the search this way never risks missing the true answer.

**The straightforward search.** With every free variable bounded to a small range, try
every combination, plug each one into the RREF rows, and keep whichever gives the
smallest total that also keeps every pivot variable a non-negative integer:

```go
func pivotValues(matrix Matrix, pivotCols, freeCols []int, assignment []int) (values map[int]int, ok bool) {
	rhsCol := len(matrix[0]) - 1
	values = make(map[int]int, len(pivotCols))
	for row, pc := range pivotCols {
		v := new(big.Rat).Set(matrix[row][rhsCol])
		for j, fc := range freeCols {
			term := new(big.Rat).Mul(matrix[row][fc], rat(int64(assignment[j])))
			v.Sub(v, term)
		}
		if !v.IsInt() || v.Sign() < 0 {
			return nil, false // this combination isn't a valid solution
		}
		values[pc] = int(v.Num().Int64())
	}
	return values, true
}
```

Across all machines in a real puzzle input, the number of free variables tops out at 3,
and their bounds stay modest — a few hundred thousand combinations for the worst machine,
under a million total. That's a small search by any measure, and this version is
correct... but running it against the real input took **2.9 seconds**, which is odd for
something searching under a million possibilities.

**Why it was slow: `big.Rat` isn't free.** The temptation is to assume RREF's fractions
always resolve to whole numbers by the time you're done, so you could skip exact
arithmetic entirely. Checking the real puzzle data first says otherwise — plenty of RREF
entries come out as genuine fractions like `1/3`, `7/10`, `-1/14`. So the *matrix* has to
stay exact. But re-doing exact-fraction arithmetic (each one a heap allocation) for every
single one of those ~900,000 candidate combinations is what actually cost the 2.9 seconds
— not the search itself, which is tiny.

**The fix: rescale once, search with plain integers.** Each *row's* denominators are fixed
before the search ever starts — they don't change per candidate. So multiply each row
through by the LCM of its own denominators exactly once, converting it to plain integer
coefficients, and do the millions of per-candidate checks with cheap `int64` arithmetic
instead:

```go
type pivotRow struct {
	pivotCol    int
	denom       int64
	rhsScaled   int64
	coeffScaled []int64 // aligned with freeCols
}

func scaledInt(r *big.Rat, scale int64) int64 {
	n := new(big.Int).Mul(r.Num(), big.NewInt(scale))
	n.Quo(n, r.Denom())
	return n.Int64()
}

func preparePivotRows(matrix Matrix, pivotCols, freeCols []int) []pivotRow {
	rhsCol := len(matrix[0]) - 1
	rows := make([]pivotRow, len(pivotCols))
	for i, pc := range pivotCols {
		row := matrix[i]

		denom := int64(1)
		denom = lcm(denom, row[rhsCol].Denom().Int64())
		for _, fc := range freeCols {
			denom = lcm(denom, row[fc].Denom().Int64())
		}

		coeffScaled := make([]int64, len(freeCols))
		for j, fc := range freeCols {
			coeffScaled[j] = scaledInt(row[fc], denom)
		}

		rows[i] = pivotRow{pc, denom, scaledInt(row[rhsCol], denom), coeffScaled}
	}
	return rows
}

func evaluate(rows []pivotRow, assignment []int) (total int, ok bool) {
	for _, row := range rows {
		scaled := row.rhsScaled
		for j, coeff := range row.coeffScaled {
			scaled -= coeff * int64(assignment[j])
		}
		if scaled%row.denom != 0 {
			return 0, false
		}
		v := scaled / row.denom
		if v < 0 {
			return 0, false
		}
		total += int(v)
	}
	for _, v := range assignment {
		total += v
	}
	return total, true
}
```

`scale` is always chosen as a multiple of the row's own denominators, so `scaledInt`'s
division is always exact — never a rounding operation, just clearing fractions that were
always going to cancel evenly. The result: the same correct answers, in about **30
milliseconds** instead of 2.9 seconds — roughly a 100x speedup, entirely from moving exact
arithmetic out of a hot loop rather than changing the algorithm's shape.

**Where this stops being "just check everything."** Brute-forcing every combination of
free variables works *here* specifically because real puzzle data keeps the free-variable
count small (≤ 3) and their bounds modest. The underlying reason it's safe to only search
at all — rather than needing calculus or something fancier — is the same fact mentioned
earlier: a linear objective over a bounded region always achieves its minimum at an edge
of that region, never in the interior. For a system with many more free variables, "try
every combination" stops being practical, and you'd reach for the real machinery built for
exactly this shape of problem — **linear programming** (the simplex method and its
relatives) — which finds that same edge/vertex without ever enumerating the whole space.

## Variants worth knowing by name

- **Gaussian elimination (→ REF)** vs. **Gauss-Jordan elimination (→ RREF)** — REF needs a
  back-substitution pass afterward; RREF hands you each pivot variable pre-solved in terms
  of whatever's free.
- **Partial pivoting** — in floating-point implementations, you choose the *largest*
  available entry as the pivot (not just any nonzero one) to keep rounding error from
  compounding. Using exact rational arithmetic (as above) sidesteps this concern entirely —
  any nonzero pivot is exactly as good as any other.
- **LU decomposition** — a closely related technique that factors a matrix into lower- and
  upper-triangular pieces during elimination, useful when you need to solve the *same*
  system against many different right-hand sides efficiently.
- **Linear programming / the simplex method** — for when a system's free variables are too
  numerous to brute-force. Gaussian elimination finds *a* solution to the equations; the
  simplex method (and other LP algorithms) is built specifically to walk from vertex to
  vertex of the feasible region and find the one that minimizes (or maximizes) a linear
  objective, without ever enumerating every point in between.

## Is there a library for this?

For general numerical linear algebra, yes: **`gonum.org/v1/gonum/mat`** is Go's closest
equivalent to Python's numpy — matrix types, LU/QR/SVD decompositions, `mat.Solve` for
linear systems, all the standard stuff. Gonum also has a `graph` subpackage (BFS, Dijkstra,
A*, etc.) that's the direct equivalent of the BFS written by hand for part one.

The reason it wasn't reached for here: **gonum's matrices are `float64`-based**, built for
scientific computing where small rounding error is an acceptable cost. This puzzle needed
*exact* integer press-counts — a floating-point `1/3` that's actually
`0.3333333333...` could round the wrong way and silently produce a press-count off by one,
which for a puzzle answer is just wrong, not "close enough." That's the whole reason for
reaching into `math/big.Rat` instead of a library: exact rational arithmetic is a much more
"roll it yourself" corner of Go than it would be in, say, Python with `sympy`. There isn't
a comparably standard, widely-adopted Go library for that specific niche.

So the general rule of thumb: if the problem tolerates approximation (physics simulation,
statistics, most "real" numerical work), reach for `gonum` the same way you'd reach for a
graph library instead of hand-writing Dijkstra. For a problem that needs exactness — like
this one — hand-writing the elimination over `math/big.Rat` wasn't a missed shortcut, it
was the correct call.
