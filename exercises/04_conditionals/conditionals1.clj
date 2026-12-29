(ns clojurelings.conditionals1
  (:require [clojure.test :refer [deftest is]]))

;; Clojure truthiness has one simple rule:
;; ONLY `nil` and `false` are falsy. Everything else—including `0`, `""`,
;; `[]`, and `{}`—is truthy!

;; TODO: Return the larger of `a` and `b` using `if`.
(defn bigger [a b]
  ___)

;; TODO: Fill in `:truthy` or `:falsy` for each value according to Clojure's rule!
(def truthiness-answers
  {:nil-val      ___
   :false-val    ___
   :zero-val     ___
   :empty-string ___
   :empty-vec    ___})

;; Don't change the tests below!
(deftest conditionals-truthiness-test
  (is (= 10 (bigger 10 8)))
  (is (= 42 (bigger 32 42)))
  (is (= 5 (bigger 5 5)))
  (let [check #(if % :truthy :falsy)]
    (is (= {:nil-val      (check nil)
            :false-val    (check false)
            :zero-val     (check 0)
            :empty-string (check "")
            :empty-vec    (check [])}
           truthiness-answers))))
