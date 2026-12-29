(ns clojurelings.macros1
  (:require [clojure.test :refer [deftest is]]))

;; Macros transform code BEFORE evaluation! That's why control-flow forms like
;; `when` and `unless` must be macros—functions evaluate all arguments eagerly.

;; TODO: Rewrite `unless` as a `defmacro` using syntax-quote (`` ` ``) and
;; unquote (`~`) so `body` is ONLY evaluated when `pred` is falsy!
(defn unless [pred body]
  (if (not pred) body))

;; Don't change the tests below!
(deftest unless-macro-test
  (is (= :ran (unless false :ran)))
  (is (nil? (unless true :ran)))
  (let [side-effect (atom false)]
    (unless true (reset! side-effect true))
    (is (false? @side-effect))))
